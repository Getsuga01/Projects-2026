using System.Collections.Generic;
using System.Security.Claims;
using System.Text.Encodings.Web;
using ApiGateway.Auth;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Http;
using Microsoft.Extensions.Logging;
using Microsoft.Extensions.Options;
using Moq;
using Xunit;

namespace ApiGateway.Tests.Auth;

public class ApiKeyAuthHandlerTest
{
    private readonly ApiKeyAuthHandler _handler;
    private readonly Mock<IOptionsMonitor<ApiKeyAuthOptions>> _optionsMock;
    private readonly Mock<ILoggerFactory> _loggerFactoryMock;
    private readonly Mock<ILogger<ApiKeyAuthHandler>> _loggerMock;
    private readonly Mock<UrlEncoder> _urlEncoderMock;
    private readonly DefaultHttpContext _httpContext;
    private readonly AuthenticationScheme _scheme;

    public ApiKeyAuthHandlerTest()
    {
        _optionsMock = new Mock<IOptionsMonitor<ApiKeyAuthOptions>>();
        _loggerFactoryMock = new Mock<ILoggerFactory>();
        _loggerMock = new Mock<ILogger<ApiKeyAuthHandler>>();
        _urlEncoderMock = new Mock<UrlEncoder>();
        _httpContext = new DefaultHttpContext();
        _scheme = new AuthenticationScheme("ApiKey", "ApiKey", typeof(ApiKeyAuthHandler));

        _loggerFactoryMock.Setup(x => x.CreateLogger(It.IsAny<string>())).Returns(_loggerMock.Object);

        _optionsMock.Setup(x => x.Get(It.IsAny<string>())).Returns(new ApiKeyAuthOptions
        {
            HeaderName = "X-Api-Key",
            ValidApiKeys = new Dictionary<string, ClientIdentity>
            {
                ["valid-api-key-123"] = new ClientIdentity
                {
                    ClientId = "test-client",
                    Name = "Test Client",
                    Scopes = new[] { "read", "write" }
                },
                ["another-valid-key-456"] = new ClientIdentity
                {
                    ClientId = "another-client",
                    Name = "Another Client",
                    Scopes = new[] { "read" }
                }
            }
        });

        _handler = new ApiKeyAuthHandler(
            _optionsMock.Object,
            _loggerFactoryMock.Object,
            _urlEncoderMock.Object);
    }

    [Fact]
    public async Task HandleAuthenticateAsync_ValidApiKey_ReturnsSuccess()
    {
        // Arrange
        _httpContext.Request.Headers["X-Api-Key"] = "valid-api-key-123";

        // Act
        var result = await _handler.AuthenticateAsync(_httpContext);

        // Assert
        Assert.NotNull(result);
        Assert.True(result.Succeeded);
        Assert.NotNull(result.Principal);
        Assert.Equal("test-client", result.Principal.FindFirst("client_id")?.Value);
        Assert.Equal("Test Client", result.Principal.FindFirst(ClaimTypes.Name)?.Value);
        Assert.Contains(result.Principal.Claims, c => c.Type == "scope" && c.Value == "read");
        Assert.Contains(result.Principal.Claims, c => c.Type == "scope" && c.Value == "write");
    }

    [Fact]
    public async Task HandleAuthenticateAsync_InvalidApiKey_ReturnsFail()
    {
        // Arrange
        _httpContext.Request.Headers["X-Api-Key"] = "invalid-api-key";

        // Act
        var result = await _handler.AuthenticateAsync(_httpContext);

        // Assert
        Assert.NotNull(result);
        Assert.False(result.Succeeded);
        Assert.Null(result.Principal);
    }

    [Fact]
    public async Task HandleAuthenticateAsync_MissingApiKey_ReturnsNoResult()
    {
        // Arrange - no X-Api-Key header

        // Act
        var result = await _handler.AuthenticateAsync(_httpContext);

        // Assert
        Assert.NotNull(result);
        Assert.False(result.Succeeded);
        Assert.Null(result.Principal);
    }

    [Fact]
    public async Task HandleAuthenticateAsync_ApiKeyWithReadOnlyScope_HasReadScope()
    {
        // Arrange
        _httpContext.Request.Headers["X-Api-Key"] = "another-valid-key-456";

        // Act
        var result = await _handler.AuthenticateAsync(_httpContext);

        // Assert
        Assert.True(result.Succeeded);
        Assert.Equal("another-client", result.Principal.FindFirst("client_id")?.Value);
        Assert.Contains(result.Principal.Claims, c => c.Type == "scope" && c.Value == "read");
        Assert.DoesNotContain(result.Principal.Claims, c => c.Type == "scope" && c.Value == "write");
    }

    [Fact]
    public void ApiKeyAuthOptions_HeaderNameDefaultsToXApiKey()
    {
        // Arrange
        var options = new ApiKeyAuthOptions();

        // Assert
        Assert.Equal("X-Api-Key", options.HeaderName);
    }
}