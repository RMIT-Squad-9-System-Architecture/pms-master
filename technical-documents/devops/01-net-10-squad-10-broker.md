---
tags: [devops, kafka, pms, milestone-2]
---
# NET-10: Squad 10 broker access for PMS

⬆ [[technical-documents/devops/00-index|DevOps]]

The Squad 10 broker owner provisions the PMS identity. The Squad 9 deployment owner runs the connectivity checks from Machine 5. Use the network route approved by both teams under the PMS plan, section 10.3. Record the observed source address privately because it can differ from the Machine 5 interface address when NAT is in use.

## Broker configuration

1. Preserve the broker's existing client and controller access. Use a hostname-verified `SASL_SSL` listener with `SCRAM-SHA-512`, a dedicated PMS principal, and the broker CA. Keep default-deny authorization enabled. For Kafka KRaft, use `StandardAuthorizer` where it is the broker's approved authorizer.
2. Limit ingress to the PMS listener to the agreed Machine 5 source. Pin the same source on the ACLs. The broker owner checks effective ACLs for the PMS principal, including wildcard grants and super-user status, before enabling the integration.
3. Provision the credential from the secret manager. The operator-only SCRAM properties file contains one `SCRAM-SHA-512` entry with `iterations=8192,password=<value from secret manager>`. Run these commands from the authorized broker administration environment using a protected admin config and file paths supplied at runtime.

```bash
kafka-configs.sh --bootstrap-server "$BROKER_BOOTSTRAP" \
  --command-config "$BROKER_ADMIN_CONFIG" --alter --entity-type users \
  --entity-name "$PMS_USER" --add-config-file "$PMS_SCRAM_CONFIG"

kafka-acls.sh --bootstrap-server "$BROKER_BOOTSTRAP" \
  --command-config "$BROKER_ADMIN_CONFIG" --add --allow-principal "User:$PMS_USER" \
  --allow-host "$MACHINE_5_SOURCE" --resource-pattern-type prefixed --topic pms. \
  --operation Create --operation Read --operation Write

kafka-acls.sh --bootstrap-server "$BROKER_BOOTSTRAP" \
  --command-config "$BROKER_ADMIN_CONFIG" --add --allow-principal "User:$PMS_USER" \
  --allow-host "$MACHINE_5_SOURCE" --resource-pattern-type literal --group pms \
  --operation Read
```

The `pms.` prefix also covers the listing, booking and reservation `.dlt` topics. The group rule is an exact match. The Squad 10 broker owner gives Squad 9 the endpoint, port, username, credential reference and CA through the agreed private handoff. Squad 9 configures the four `PMS_KAFKA_SQUAD10_*` variables in the [[technical-documents/devops/00-index|deploy variable registry]]. The CA is a PEM file mounted into PMS.

Kafka references [SASL/SCRAM configuration](https://kafka.apache.org/41/security/authentication-using-sasl/) and [authorization and ACLs](https://kafka.apache.org/41/security/authorization-and-acls/).

## Verify from Machine 5

Use a new disposable `pms.` topic and an existing empty control topic outside `pms.` created by the broker owner for this test. Use the PMS client config with TLS hostname verification and the PMS credential. Run the consumer check before the live PMS listener starts or in a coordinated window because it joins the `pms` consumer group.

```bash
kafka-topics.sh --bootstrap-server "$PMS_KAFKA_SQUAD10_BOOTSTRAP_SERVERS" \
  --command-config "$PMS_CLIENT_CONFIG" --create \
  --topic "$NET10_PMS_TEST_TOPIC" --partitions 3

probe="NET-10-$(date -u +%s)"
printf '%s\n' "$probe" | kafka-console-producer.sh \
  --bootstrap-server "$PMS_KAFKA_SQUAD10_BOOTSTRAP_SERVERS" \
  --producer.config "$PMS_CLIENT_CONFIG" --topic "$NET10_PMS_TEST_TOPIC"

kafka-console-consumer.sh --bootstrap-server "$PMS_KAFKA_SQUAD10_BOOTSTRAP_SERVERS" \
  --consumer.config "$PMS_CLIENT_CONFIG" --topic "$NET10_PMS_TEST_TOPIC" --group pms \
  --consumer-property enable.auto.commit=false --from-beginning --max-messages 1 \
  --timeout-ms 15000 | grep -Fxq "$probe"

denial=$(kafka-console-consumer.sh --bootstrap-server "$PMS_KAFKA_SQUAD10_BOOTSTRAP_SERVERS" \
  --consumer.config "$PMS_CLIENT_CONFIG" --topic "$NET10_DENIED_TOPIC" --group pms \
  --consumer-property allow.auto.create.topics=false --consumer-property enable.auto.commit=false \
  --max-messages 1 --timeout-ms 10000 2>&1) || true
printf '%s\n' "$denial" | grep -Fq TopicAuthorizationException
```

Check that time synchronization is active and the clock is synchronized on every host that produces or consumes `pms.*`. On systemd hosts use `timedatectl show -p NTPSynchronized --value`. With chrony, use `chronyc tracking` and confirm a synchronized reference and normal leap status. Record only the result and any measured clock offset. The owner removes the disposable test topics using the broker administration account.

## Evidence

Kafka 4.1.1 lab passed TLS/SCRAM authentication, creation of a `pms.` topic and its `.dlt`, production and consumption with group `pms`, and authorization denial for both an outside topic and another group. The Machine 5 network route, live ACL enforcement and NTP still require a live verification. Paste a redacted pass/fail summary into the deployment issue and keep credentials, endpoints and addresses in the private handoff.
