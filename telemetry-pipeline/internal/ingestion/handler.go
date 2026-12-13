package ingestion

import (
	"encoding/json"
	"net/http"
	"time"

	"github.com/portifolio/telemetry-pipeline/internal/buffer"
	"github.com/portifolio/telemetry-pipeline/internal/events"
	"github.com/prometheus/client_golang/prometheus"
	"github.com/prometheus/client_golang/prometheus/promauto"
)

var (
	ingestRequestsTotal = promauto.NewCounterVec(
		prometheus.CounterOpts{
			Name: "ingest_requests_total",
			Help: "Total number of ingest requests by status",
		},
		[]string{"status"},
	)

	ingestBufferPending = promauto.NewGauge(
		prometheus.GaugeOpts{
			Name: "ingest_buffer_pending",
			Help: "Current number of pending events in buffer",
		},
	)

	ingestEventSize = promauto.NewHistogram(
		prometheus.HistogramOpts{
			Name:    "ingest_event_size_bytes",
			Help:    "Size of ingested events in bytes",
			Buckets: prometheus.ExponentialBuckets(100, 2, 10),
		},
	)
)

// IngestHandlerConfig holds configuration for the ingest handler.
type IngestHandlerConfig struct {
	// BackpressureThreshold is the fraction of buffer capacity (0.0-1.0) at which to start returning 429.
	// Default: 0.8 (80%)
	BackpressureThreshold float64
}

// IngestHandler handles POST /ingest requests with backpressure.
type IngestHandler struct {
	buffer            buffer.Buffer
	config            IngestHandlerConfig
	backpressureLimit int64
}

// NewIngestHandler creates a new ingest handler.
func NewIngestHandler(buf buffer.Buffer, config IngestHandlerConfig) *IngestHandler {
	if config.BackpressureThreshold <= 0 {
		config.BackpressureThreshold = 0.8
	}
	if config.BackpressureThreshold > 1.0 {
		config.BackpressureThreshold = 1.0
	}

	return &IngestHandler{
		buffer: buf,
		config: config,
	}
}

// ServeHTTP handles the HTTP request for ingestion.
func (h *IngestHandler) ServeHTTP(w http.ResponseWriter, r *http.Request) {
	ctx := r.Context()

	// Update buffer pending metric
	pending := h.buffer.Pending()
	ingestBufferPending.Set(float64(pending))

	// Check backpressure
	if h.shouldApplyBackpressure(pending) {
		ingestRequestsTotal.WithLabelValues("429").Inc()
		w.Header().Set("Content-Type", "application/json")
		w.WriteHeader(http.StatusTooManyRequests)
		_, _ = w.Write([]byte(`{"error":"buffer near capacity, try again later"}`))
		return
	}

	// Only accept POST
	if r.Method != http.MethodPost {
		ingestRequestsTotal.WithLabelValues("405").Inc()
		w.Header().Set("Content-Type", "application/json")
		w.WriteHeader(http.StatusMethodNotAllowed)
		_, _ = w.Write([]byte(`{"error":"method not allowed"}`))
		return
	}

	// Parse JSON body
	var event events.Event
	if err := json.NewDecoder(r.Body).Decode(&event); err != nil {
		ingestRequestsTotal.WithLabelValues("400").Inc()
		w.Header().Set("Content-Type", "application/json")
		w.WriteHeader(http.StatusBadRequest)
		_, _ = w.Write([]byte(`{"error":"invalid JSON payload"}`))
		return
	}

	// Validate event
	if err := event.Validate(); err != nil {
		ingestRequestsTotal.WithLabelValues("400").Inc()
		w.Header().Set("Content-Type", "application/json")
		w.WriteHeader(http.StatusBadRequest)
		_, _ = w.Write([]byte(`{"error":"` + err.Error() + `"}`))
		return
	}

	// Record event size
	eventBytes, _ := json.Marshal(event)
	ingestEventSize.Observe(float64(len(eventBytes)))

	// Convert to non-pointer value for storage
	storageEvent := event
	if storageEvent.Value != nil {
		v := *storageEvent.Value
		storageEvent.Value = &v
	}

	// Enqueue event
	if err := h.buffer.Enqueue(ctx, storageEvent); err != nil {
		if err == buffer.ErrBufferFull {
			ingestRequestsTotal.WithLabelValues("429").Inc()
			w.Header().Set("Content-Type", "application/json")
			w.WriteHeader(http.StatusTooManyRequests)
			_, _ = w.Write([]byte(`{"error":"buffer full"}`))
			return
		}
		ingestRequestsTotal.WithLabelValues("500").Inc()
		w.Header().Set("Content-Type", "application/json")
		w.WriteHeader(http.StatusInternalServerError)
		_, _ = w.Write([]byte(`{"error":"internal server error"}`))
		return
	}

	// Success
	ingestRequestsTotal.WithLabelValues("202").Inc()
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(http.StatusAccepted)
	_, _ = w.Write([]byte(`{"status":"accepted"}`))
}

// shouldApplyBackpressure checks if we should return 429 based on buffer capacity.
func (h *IngestHandler) shouldApplyBackpressure(pending int64) bool {
	return pending >= h.backpressureLimit
}

// SetBackpressureLimit sets the pending count at which to apply backpressure.
// This is called during initialization when buffer capacity is known.
func (h *IngestHandler) SetBackpressureLimit(limit int64) {
	h.backpressureLimit = int64(float64(limit) * h.config.BackpressureThreshold)
}

// HealthHandler handles GET /health requests.
func HealthHandler(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(http.StatusOK)
	_, _ = w.Write([]byte(`{"status":"healthy","timestamp":` + time.Now().Format(time.RFC3339) + `}`))
}
