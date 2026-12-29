/**
 * SignalR server tối giản trên Spring WebSocket: giao thức JSON hub v1, chỉ transport WebSockets.
 * Client dùng thư viện {@code @microsoft/signalr} như với ASP.NET Core.
 * <p>
 * Phạm vi: server → client (Invocation), Ping, Close. Hub không có phương thức gọi từ client;
 * client gọi Invocation sẽ nhận Completion lỗi. Thao tác đọc/đánh dấu đã đọc đi qua REST.
 *
 * @see <a href="https://github.com/dotnet/aspnetcore/blob/main/src/SignalR/docs/specs/HubProtocol.md">HubProtocol</a>
 * @see <a href="https://github.com/dotnet/aspnetcore/blob/main/src/SignalR/docs/specs/TransportProtocols.md">TransportProtocols</a>
 */
package com.unou.infrastructure.realtime.signalr;
