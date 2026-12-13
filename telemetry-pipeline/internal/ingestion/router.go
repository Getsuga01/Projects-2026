package ingestion

import (
	"net/http"

	"github.com/prometheus/client_golang/prometheus"
	"github.com/prometheus/client_golang/prometheus/promhttp"
)

// Router creates an HTTP handler with all ingestion routes.
func NewRouter(handler *IngestHandler) http.Handler {
	mux := http.NewServeMux()

	// Ingestion endpoint
	mux.Handle("/ingest", handler)

	// Health check endpoint
	mux.HandleFunc("/health", HealthHandler)

	// Prometheus metrics endpoint
	mux.Handle("/metrics", promhttp.HandlerFor(
		prometheus.DefaultGatherer,
		promhttp.HandlerOpts{},
	))

	return mux
}

// NewRouterWithRegistry creates a router with a custom Prometheus registry.
func NewRouterWithRegistry(handler *IngestHandler, reg *prometheus.Registry) http.Handler {
	mux := http.NewServeMux()

	mux.Handle("/ingest", handler)
	mux.HandleFunc("/health", HealthHandler)
	mux.Handle("/metrics", promhttp.HandlerFor(reg, promhttp.HandlerOpts{}))

	return mux
}
