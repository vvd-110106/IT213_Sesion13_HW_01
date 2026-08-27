package org.example.session13;

import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.mcp.client.McpSyncClient;
import org.springframework.ai.mcp.client.McpClient;
import org.springframework.ai.mcp.client.transport.ServerParameters;
import org.springframework.ai.mcp.client.transport.stdio.StdioClientTransport;

import java.time.Duration;
import java.util.Map;

@Configuration
public class McpClientConfig {

    private McpSyncClient postgresClient;
    private McpSyncClient filesystemClient;

    @Bean
    public McpSyncClient postgresMcpClient() {
        ServerParameters params = ServerParameters.builder("npx.cmd")
                .args("-y", "@modelcontextprotocol/server-postgres", "postgresql://localhost:5432/rikkei_logistics_db")
                .build();

        StdioClientTransport transport = new StdioClientTransport(params);

        postgresClient = McpClient.sync(transport,
                Map.of("requestTimeout", Duration.ofSeconds(15)));
        
        postgresClient.initialize();
        return postgresClient;
    }

    @Bean
    public McpSyncClient filesystemMcpClient() {
        String safePath = "C:/data/logistics/".replace("\\", "/");
        
        ServerParameters params = ServerParameters.builder("npx.cmd")
                .args("-y", "@modelcontextprotocol/server-filesystem", safePath)
                .build();

        StdioClientTransport transport = new StdioClientTransport(params);

        filesystemClient = McpClient.sync(transport, 
                Map.of("requestTimeout", Duration.ofSeconds(15)));
                
        filesystemClient.initialize();
        return filesystemClient;
    }

    @PreDestroy
    public void cleanup() {
        if (postgresClient != null) {
            try {
                postgresClient.close();
            } catch (Exception e) {
                // Ignore
            }
        }
        if (filesystemClient != null) {
            try {
                filesystemClient.close();
            } catch (Exception e) {
                // Ignore
            }
        }
    }
}
