package ch.joelbytes.runstack.connectapi;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConnectApiSyncStateRepository extends JpaRepository<ConnectApiSyncState, Short> {
}
