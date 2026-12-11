import { http } from './http'

type ApiResp<T> = { code: number; message: string; data: T }
type PageResp<T> = { current: number; size: number; total: number; records: T[] }

export async function login(username: string, password: string) {
  const { data } = await http.post<ApiResp<{ accessToken: string }>>('/auth/login', { username, password })
  return data
}

export async function getAccount() {
  const { data } = await http.get<ApiResp<{ balance: number; currency: string }>>('/me/account')
  return data
}

export async function listApiKeys() {
  const { data } = await http.get<ApiResp<Array<{ id: number; name: string; keyPrefix: string; status: number }>>>('/apikeys')
  return data
}

export async function createApiKey(name: string) {
  const { data } = await http.post<ApiResp<{ apiKey: string; keyPrefix: string; id: number; name: string }>>('/apikeys', { name })
  return data
}

export async function disableApiKey(id: number) {
  const { data } = await http.patch<ApiResp<void>>(`/apikeys/${id}/disable`)
  return data
}

export async function getApiKeyPolicy(id: number) {
  const { data } = await http.get<ApiResp<{ dailyLimit: number; monthlyLimit: number; rpmLimit: number }>>(`/apikeys/${id}/policy`)
  return data
}

export async function getApiKeyStats(id: number, days = 30) {
  const { data } = await http.get<ApiResp<{ totalRequests: number; successRequests: number; successRate: number; totalCost: number; totalTokens: number; avgLatencyMs: number }>>(
    `/apikeys/${id}/stats`, { params: { days } })
  return data
}

export async function updateApiKeyPolicy(id: number, payload: { dailyLimit: number; monthlyLimit: number; rpmLimit: number }) {
  const { data } = await http.put<ApiResp<void>>(`/apikeys/${id}/policy`, payload)
  return data
}

export async function chatCompletions(model: string, prompt: string) {
  const { data } = await http.post<ApiResp<any>>('/relay/chat/completions', {
    model,
    messages: [{ role: 'user', content: prompt }],
    temperature: 0.7,
  })
  return data
}

export async function listChannels() {
  const { data } = await http.get<ApiResp<Array<{ id: number; name: string; baseUrl: string; upstreamApiKey: string; defaultModel: string; status: number }>>>('/admin/channels')
  return data
}

export async function createChannel(payload: { name: string; baseUrl: string; upstreamApiKey: string; defaultModel: string; priority?: number }) {
  const { data } = await http.post<ApiResp<any>>('/admin/channels', payload)
  return data
}

export async function disableChannel(id: number) {
  const { data } = await http.patch<ApiResp<void>>(`/admin/channels/${id}/disable`)
  return data
}

export async function enableChannel(id: number) {
  const { data } = await http.patch<ApiResp<void>>(`/admin/channels/${id}/enable`)
  return data
}

export async function testChannel(id: number) {
  const { data } = await http.post<ApiResp<{ ok: boolean; models?: any[]; error?: string }>>(`/admin/channels/${id}/test`)
  return data
}

export async function listModelPricing() {
  const { data } = await http.get<ApiResp<Array<{ id: number; model: string; inputPricePer1k: number; outputPricePer1k: number; status: number }>>>('/admin/model-pricing')
  return data
}

export async function upsertModelPricing(payload: { model: string; inputPricePer1k: number; outputPricePer1k: number }) {
  const { data } = await http.post<ApiResp<void>>('/admin/model-pricing', payload)
  return data
}

export async function listRequestLogs(params: {
  current: number
  size: number
  model?: string
  success?: number | ''
  startAt?: string
  endAt?: string
}) {
  const { data } = await http.get<ApiResp<PageResp<{ id: number; model: string; success: number; latencyMs: number; totalTokens: number; estimatedCost: number; createdAt: string }>>>(
    '/admin/request-logs',
    { params },
  )
  return data
}

export async function getRequestLogStats() {
  const { data } = await http.get<ApiResp<{ totalRequests: number; successRequests: number; successRate: number; totalCost: number; totalTokens: number; avgLatencyMs: number }>>(
    '/admin/request-logs/stats',
  )
  return data
}

export async function getMyRequestStats() {
  const { data } = await http.get<ApiResp<{ totalRequests: number; successRequests: number; successRate: number; totalCost: number; totalTokens: number; avgLatencyMs: number }>>(
    '/admin/request-logs/stats',
  )
  return data
}

export async function getMetricsOverview(days = 7) {
  const { data } = await http.get<ApiResp<{
    totalRequests: number
    successRequests: number
    successRate: number
    totalCost: number
    totalTokens: number
    avgLatencyMs: number
  }>>('/admin/metrics/overview', { params: { days } })
  return data
}

export async function getMetricsDaily(days = 7) {
  const { data } = await http.get<ApiResp<Array<{
    day: string
    totalRequests: number
    successRequests: number
    totalCost: number
    totalTokens: number
  }>>>('/admin/metrics/daily', { params: { days } })
  return data
}

export async function getMetricsModels(days = 7, limit = 10) {
  const { data } = await http.get<ApiResp<Array<{
    model: string
    totalRequests: number
    successRequests: number
    totalCost: number
    totalTokens: number
  }>>>('/admin/metrics/models', { params: { days, limit } })
  return data
}

export async function adminListUsers() {
  const { data } = await http.get<ApiResp<Array<{ id: number; username: string; nickname: string; status: number; balance: number; currency: string }>>>('/admin/users')
  return data
}

export async function adminCreateUser(payload: { username: string; password: string; nickname: string }) {
  const { data } = await http.post<ApiResp<any>>('/admin/users', payload)
  return data
}

export async function adminRechargeUser(userId: number, amount: number) {
  const { data } = await http.post<ApiResp<any>>(`/admin/users/${userId}/recharge`, { amount })
  return data
}

export async function adminUserStats(userId: number, days = 30) {
  const { data } = await http.get<ApiResp<{ totalRequests: number; successRequests: number; successRate: number; totalCost: number; totalTokens: number; avgLatencyMs: number }>>(
    `/admin/users/${userId}/stats`,
    { params: { days } },
  )
  return data
}

export async function getMyLedger(current = 1, size = 20) {
  const { data } = await http.get<ApiResp<PageResp<{
    id: number; changeType: string; amount: number; balanceBefore: number; balanceAfter: number;
    referenceType: string; referenceId: string; note: string; createdAt: string
  }>>>('/me/ledger', { params: { current, size } })
  return data
}

export async function adminUserLedger(userId: number, current = 1, size = 20) {
  const { data } = await http.get<ApiResp<PageResp<{
    id: number; changeType: string; amount: number; balanceBefore: number; balanceAfter: number;
    referenceType: string; referenceId: string; note: string; createdAt: string
  }>>>(`/admin/users/${userId}/ledger`, { params: { current, size } })
  return data
}

export async function getModelCatalog(provider?: string) {
  const params = provider ? { provider } : {}
  const { data } = await http.get<ApiResp<Array<{
    id: number; model: string; provider: string; inputPricePer1k: number; outputPricePer1k: number; currency: string
  }>>>('/me/models', { params })
  return data
}
