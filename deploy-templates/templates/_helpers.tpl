{{- define "form-schema-provider.name" }}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{- define "form-schema-provider.certificate.mongodbSecretName" -}}
{{- printf "%s-client-tls-mongodb" (include "form-schema-provider.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end }}

{{- define "form-schema-provider.chart" }}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{- define "form-schema-provider.labels" }}
helm.sh/chart: {{ include "form-schema-provider.chart" . }}
{{ include "form-schema-provider.selectorLabels" . }}
{{- if .Chart.AppVersion }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
{{- end }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{- define "form-schema-provider.selectorLabels" }}
app.kubernetes.io/name: {{ include "form-schema-provider.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{- define "form-schema-provider.serviceAccountName" }}
{{- if .Values.serviceAccount.create }}
{{- default (include "form-schema-provider.name" .) .Values.serviceAccount.name }}
{{- else }}
{{- default "default" .Values.serviceAccount.name }}
{{- end }}
{{- end }}

{{- define "keycloak.urlPrefix" }}
{{- printf "%s%s%s" .Values.keycloak.url "/realms/" .Release.Namespace }}
{{- end }}

{{- define "issuer.citizen-portal" }}
{{- printf "%s-%s" (include "keycloak.urlPrefix" .) (index .Values.keycloak.realms "citizen-portal") }}
{{- end }}

{{- define "issuer.admin" }}
{{- printf "%s-%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.admin }}
{{- end }}

{{- define "issuer.officer-portal" -}}
{{- printf "%s-%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.officerPortal -}}
{{- end }}

{{- define "jwksUri.citizen-portal" }}
{{- printf "%s-%s%s" (include "keycloak.urlPrefix" .) (index .Values.keycloak.realms "citizen-portal") .Values.keycloak.certificatesEndpoint }}
{{- end }}

{{- define "jwksUri.admin" }}
{{- printf "%s-%s%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.admin .Values.keycloak.certificatesEndpoint }}
{{- end }}

{{- define "jwksUri.officer-portal" -}}
{{- printf "%s-%s%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.officerPortal .Values.keycloak.certificatesEndpoint -}}
{{- end }}

{{- define "database.name" }}
{{- if .Values.mongodb.databaseOverride }}
{{- .Values.mongodb.databaseOverride }}
{{- else }}
{{- $clusterName := .Values.clusterName | replace "-" "_" }}
{{- $releaseNameSpace := .Release.Namespace | replace "-" "_" }}
{{- printf "%s_%s_%s" $clusterName $releaseNameSpace .Values.mongodb.database }}
{{- end }}
{{- end }}

{{- define "traffic.excludeOutboundPorts" }}
{{- $ports := list }}
{{- if .Values.sentinel.port }}
{{- $ports = append $ports .Values.sentinel.port }}
{{- end }}
{{- if .Values.extraTrafficExcludeOutboundPorts }}
{{- $ports = append $ports .Values.extraTrafficExcludeOutboundPorts }}
{{- end }}
{{- if $ports }}
{{- join "," $ports }}
{{- end }}
{{- end }}

{{- define "form-schema-provider.istioResources" }}
{{- if .Values.istio.sidecar.resources.limits.cpu }}
sidecar.istio.io/proxyCPULimit: {{ .Values.istio.sidecar.resources.limits.cpu | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.limits.memory }}
sidecar.istio.io/proxyMemoryLimit: {{ .Values.istio.sidecar.resources.limits.memory | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.requests.cpu }}
sidecar.istio.io/proxyCPU: {{ .Values.istio.sidecar.resources.requests.cpu | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.requests.memory }}
sidecar.istio.io/proxyMemory: {{ .Values.istio.sidecar.resources.requests.memory | quote }}
{{- end }}
{{- end }}
