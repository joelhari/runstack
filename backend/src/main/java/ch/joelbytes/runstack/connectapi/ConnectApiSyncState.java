package ch.joelbytes.runstack.connectapi;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "connect_api_sync_state")
public class ConnectApiSyncState {
    @Id
    @Column(name = "id")
    private Short id;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "last_successful_sync_at", nullable = false)
    private Instant lastSuccessfulSyncAt;

    public Short getId() {
        return id;
    }
    public void setId(Short id) {
        this.id = id;
    }
    public Instant getLastSuccessfulSyncAt() {
        return lastSuccessfulSyncAt;
    }
    public void setLastSuccessfulSyncAt(Instant lastSuccessfulSyncAt) {
        this.lastSuccessfulSyncAt = lastSuccessfulSyncAt;
    }
}
