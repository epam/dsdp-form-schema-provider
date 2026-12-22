# form-schema-provider

![Version: 1.9.10](https://img.shields.io/badge/Version-1.9.10-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 1.9.10](https://img.shields.io/badge/AppVersion-1.9.10-informational?style=flat-square)
form-schema-provider
**Homepage:** <https://github.com/epam/dsdp-form-schema-provider>
## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| DEV Team |  |  |
## Source Code

* <https://github.com/epam/dsdp-form-schema-provider>

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| certificate.issuerName | string | `""` |  |
| certificate.mongodb.enabled | bool | `false` |  |
| clusterName | string | `""` |  |
| config.tracing.samplingProbability | float | `0.1` |  |
| container.extraEnvVars | string | `""` |  |
| container.extraVolumeMounts | string | `""` |  |
| container.extraVolumes | string | `""` |  |
| container.livenessProbe | string | `"httpGet:\n  path: /actuator/health/liveness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 1\ninitialDelaySeconds: 180\nperiodSeconds: 20\nsuccessThreshold: 1\ntimeoutSeconds: 5\n"` |  |
| container.port | int | `8080` |  |
| container.readinessProbe | string | `"httpGet:\n  path: /actuator/health/readiness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 30\ninitialDelaySeconds: 25\nperiodSeconds: 10\nsuccessThreshold: 1\ntimeoutSeconds: 1\n"` |  |
| container.resources.limits | object | `{}` |  |
| container.resources.requests | object | `{}` |  |
| container.securityContext | object | `{}` |  |
| dnsPolicy | string | `"ClusterFirst"` |  |
| dnsWildcard | string | `""` |  |
| extraTrafficExcludeOutboundPorts | string | `""` |  |
| global.deploymentMode | string | `nil` |  |
| global.deploymentStrategy | string | `"Recreate"` |  |
| global.drdp.enabled | bool | `false` |  |
| global.imagePullSecrets | list | `[]` |  |
| image.digest | string | `""` |  |
| image.pullPolicy | string | `"Always"` |  |
| image.pullSecrets[0] | string | `"regcred"` |  |
| image.repository | string | `"form-schema-provider"` |  |
| image.tag | string | `"latest"` |  |
| ingress.enabled | bool | `true` |  |
| ingress.ingressClassName | string | `""` |  |
| ingress.istioGatewayPort | int | `443` |  |
| istio.sidecar.enabled | bool | `true` |  |
| istio.sidecar.requestsLimitsEnabled | bool | `true` |  |
| istio.sidecar.resources.limits | object | `{}` |  |
| istio.sidecar.resources.requests | object | `{}` |  |
| jaegerTracing.enabled | bool | `false` |  |
| keycloak.certificatesEndpoint | string | `"/protocol/openid-connect/certs"` |  |
| keycloak.realms.admin | string | `"admin"` |  |
| keycloak.realms.citizen-portal | string | `"citizen-portal"` |  |
| keycloak.realms.officerPortal | string | `"officer-portal"` |  |
| keycloak.url | string | `""` |  |
| logLevel | string | `"info"` |  |
| mongodb.appSecretName | string | `"mongodb-app-secrets"` |  |
| mongodb.autoIndexCreation | bool | `true` |  |
| mongodb.database | string | `"form_schema_provider"` |  |
| mongodb.databaseOverride | string | `""` |  |
| mongodb.integrationSecretName | string | `"mongodb-connection-details"` |  |
| mongodb.replicaset.enabled | bool | `false` |  |
| mongodb.ssl.enabled | bool | `false` |  |
| mongodb.ssl.mountPath | string | `"/opt/mongodb/ssl"` |  |
| networkPolicy.enabled | bool | `true` |  |
| networkPolicy.extraIngressFrom | list | `[]` |  |
| networkPolicy.ingressFrom[0].podSelector.matchLabels."app.kubernetes.io/name" | string | `"form-submission-validation"` |  |
| networkPolicy.ingressFrom[1].podSelector.matchLabels."app.kubernetes.io/name" | string | `"kong"` |  |
| networkPolicy.ingressFrom[2].podSelector.matchLabels.app | string | `"tekton"` |  |
| networkPolicy.localDevelopmentIngressFrom[0].podSelector.matchLabels.istio | string | `"ingressgateway"` |  |
| nodeSelector | object | `{}` |  |
| otelExporter.endpoint | string | `"http://jaeger-collector.opentelemetry-operator:4318/v1/traces"` |  |
| podSecurityContext | object | `{}` |  |
| replicas | int | `1` |  |
| schedulerName | string | `"default-scheduler"` |  |
| sentinel.host | string | `""` |  |
| sentinel.port | string | `""` |  |
| sentinel.secretName | string | `"redis-auth"` |  |
| sentinel.ssl | object | `{}` |  |
| service.port | int | `8080` |  |
| serviceAccount.create | bool | `true` |  |
| serviceMonitor.enabled | bool | `false` |  |
| serviceMonitor.interval | string | `"15s"` |  |
| serviceMonitor.kiali.enabled | bool | `false` |  |
| serviceMonitor.kiali.interval | string | `"15s"` |  |
| serviceMonitor.kiali.port | int | `15090` |  |
| serviceMonitor.kiali.scrapePath | string | `"/stats/prometheus"` |  |
| serviceMonitor.scrapePath | string | `"/actuator/prometheus"` |  |
| terminationGracePeriodSeconds | int | `30` |  |
