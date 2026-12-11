<template>
  <div class="landing">
    <header class="landing-header">
      <div class="logo">{{ $t('app.name') }}</div>
      <div class="header-actions">
        <button class="lang-btn" @click="i18n.toggle()">{{ i18n.opposite.value === 'zh' ? '中文' : 'English' }}</button>
        <RouterLink to="/login" class="btn-outline">{{ $t('landing.signin') }}</RouterLink>
        <RouterLink to="/register" class="btn-primary">{{ $t('landing.start') }}</RouterLink>
      </div>
    </header>

    <section class="hero">
      <h1>{{ $t('landing.title') }}</h1>
      <p class="hero-sub">{{ $t('landing.subtitle') }}</p>
      <div class="hero-actions">
        <RouterLink to="/register" class="btn-primary btn-lg">{{ $t('landing.start') }}</RouterLink>
        <RouterLink to="/login" class="btn-outline btn-lg">{{ $t('landing.signin') }}</RouterLink>
      </div>
      <div class="hero-code">
        <div class="code-header"><span class="dot red"></span><span class="dot yellow"></span><span class="dot green"></span><span class="code-title">{{ $t('landing.quickstart') }}</span></div>
        <pre>curl https://your-domain/api/relay/chat/completions \
  -H "X-API-Key: sk-your-key" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-4o-mini",
    "messages": [{"role":"user","content":"Hello!"}]
  }'</pre>
      </div>
    </section>

    <section class="features">
      <h2>{{ $t('landing.why') }}</h2>
      <div class="feature-grid">
        <div class="feature-card">
          <div class="feature-icon">&#9889;</div>
          <h3>{{ $t('feature.unified') }}</h3>
          <p>{{ $t('feature.unified.desc') }}</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">&#128176;</div>
          <h3>{{ $t('feature.pricing') }}</h3>
          <p>{{ $t('feature.pricing.desc') }}</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">&#128273;</div>
          <h3>{{ $t('feature.keys') }}</h3>
          <p>{{ $t('feature.keys.desc') }}</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">&#128200;</div>
          <h3>{{ $t('feature.observability') }}</h3>
          <p>{{ $t('feature.observability.desc') }}</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">&#128274;</div>
          <h3>{{ $t('feature.secure') }}</h3>
          <p>{{ $t('feature.secure.desc') }}</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">&#127919;</div>
          <h3>{{ $t('feature.selfhost') }}</h3>
          <p>{{ $t('feature.selfhost.desc') }}</p>
        </div>
      </div>
    </section>

    <section class="pricing">
      <h2>{{ $t('landing.pricing') }}</h2>
      <p class="muted">{{ $t('landing.pricing.sub') }}</p>
      <div class="pricing-grid">
        <div class="pricing-card highlight">
          <h3>{{ $t('landing.free') }}</h3>
          <div class="price">$20 <span>{{ $t('landing.free.credits') }}</span></div>
          <ul>
            <li>{{ $t('models.subtitle') }}</li>
            <li>{{ $t('feature.keys.desc') }}</li>
            <li>60 RPM</li>
            <li>{{ $t('feature.observability.desc') }}</li>
          </ul>
          <RouterLink to="/register" class="btn-primary" style="width:100%;text-align:center">{{ $t('landing.start') }}</RouterLink>
        </div>
        <div class="pricing-card">
          <h3>{{ $t('landing.payg') }}</h3>
          <div class="price">{{ $t('landing.payg.amount') }} <span style="font-size:14px;color:#94a3b8;font-weight:400">top-up</span></div>
          <ul>
            <li>{{ $t('feature.keys.desc') }}</li>
            <li>{{ $t('feature.secure') }}</li>
            <li>{{ $t('feature.observability.desc') }}</li>
          </ul>
          <RouterLink to="/register" class="btn-outline" style="width:100%;text-align:center">{{ $t('landing.start') }}</RouterLink>
        </div>
      </div>
    </section>

    <footer class="landing-footer"><p>&copy; 2026 {{ $t('landing.footer') }}</p></footer>
  </div>
</template>

<script setup lang="ts">
import { i18n } from '../stores/i18n'
function $t(key: string) { return i18n.t(key) }
</script>

<style scoped>
.landing { background: #0f172a; color: #e2e8f0; min-height: 100vh; }
.landing-header { display: flex; align-items: center; justify-content: space-between; padding: 16px 40px; border-bottom: 1px solid #1e293b; }
.logo { font-weight: 800; font-size: 22px; color: #60a5fa; }
.header-actions { display: flex; gap: 12px; align-items: center; }
.lang-btn {
  background: transparent; color: #94a3b8; border: 1px solid #334155;
  padding: 8px 14px; font-size: 13px; border-radius: 8px; cursor: pointer;
}
.lang-btn:hover { border-color: #60a5fa; color: #60a5fa; }
.btn-primary { background: #2563eb; color: #fff; padding: 10px 24px; border-radius: 8px; text-decoration: none; font-weight: 600; display: inline-block; transition: background .2s; }
.btn-primary:hover { background: #1d4ed8; }
.btn-outline { background: transparent; color: #94a3b8; padding: 10px 24px; border: 1px solid #334155; border-radius: 8px; text-decoration: none; font-weight: 600; transition: all .2s; }
.btn-outline:hover { border-color: #60a5fa; color: #60a5fa; }
.btn-lg { padding: 14px 32px; font-size: 16px; }
.hero { text-align: center; padding: 80px 40px 60px; max-width: 800px; margin: 0 auto; }
.hero h1 { font-size: 48px; font-weight: 800; line-height: 1.15; margin-bottom: 20px; background: linear-gradient(135deg, #60a5fa, #a78bfa); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }
.hero-sub { font-size: 18px; color: #94a3b8; line-height: 1.6; margin-bottom: 32px; }
.hero-actions { display: flex; gap: 16px; justify-content: center; margin-bottom: 48px; }
.hero-code { text-align: left; max-width: 600px; margin: 0 auto; border-radius: 12px; overflow: hidden; border: 1px solid #1e293b; }
.code-header { background: #1e293b; padding: 8px 16px; display: flex; align-items: center; gap: 8px; }
.dot { width: 10px; height: 10px; border-radius: 50%; }
.dot.red { background: #ef4444; } .dot.yellow { background: #f59e0b; } .dot.green { background: #22c55e; }
.code-title { color: #64748b; font-size: 12px; margin-left: 8px; }
.hero-code pre { background: #0f172a; color: #94a3b8; padding: 16px; font-size: 13px; margin: 0; border: none; border-radius: 0; max-height: none; }
.features { padding: 80px 40px; max-width: 1100px; margin: 0 auto; }
.features h2 { text-align: center; font-size: 32px; margin-bottom: 48px; }
.feature-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px; }
.feature-card { background: #1e293b; border: 1px solid #334155; border-radius: 12px; padding: 28px; transition: border-color .2s; }
.feature-card:hover { border-color: #60a5fa; }
.feature-icon { font-size: 28px; margin-bottom: 12px; }
.feature-card h3 { margin: 0 0 8px; font-size: 18px; }
.feature-card p { color: #94a3b8; font-size: 14px; line-height: 1.5; margin: 0; }
.pricing { padding: 80px 40px; max-width: 800px; margin: 0 auto; text-align: center; }
.pricing h2 { font-size: 32px; margin-bottom: 8px; }
.pricing-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 24px; margin-top: 40px; }
.pricing-card { background: #1e293b; border: 1px solid #334155; border-radius: 12px; padding: 32px; text-align: left; }
.pricing-card.highlight { border-color: #2563eb; }
.pricing-card h3 { margin: 0 0 16px; font-size: 20px; }
.price { font-size: 32px; font-weight: 800; margin-bottom: 20px; }
.price span { font-size: 14px; color: #94a3b8; font-weight: 400; }
.pricing-card ul { list-style: none; padding: 0; margin: 0 0 24px; }
.pricing-card li { padding: 8px 0; color: #94a3b8; font-size: 14px; }
.pricing-card li::before { content: '\2713'; color: #22c55e; margin-right: 8px; }
.landing-footer { text-align: center; padding: 40px; color: #475569; font-size: 13px; border-top: 1px solid #1e293b; }
@media (max-width: 768px) {
  .feature-grid { grid-template-columns: 1fr; }
  .pricing-grid { grid-template-columns: 1fr; }
  .hero h1 { font-size: 32px; }
  .hero-actions { flex-direction: column; align-items: center; }
}
</style>
