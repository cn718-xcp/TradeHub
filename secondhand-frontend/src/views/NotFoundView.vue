<template>
  <div class="not-found th-auth-page">
    <div class="content">
      <div class="code">404</div>
      <h1>页面未找到</h1>
      <p>您访问的页面不存在或已被移除</p>
      <el-button type="primary" size="large" round @click="$router.push('/user')">
        返回 TradeHub 首页
      </el-button>
    </div>
  </div>
</template>

<style scoped>
.not-found {
  text-align: center;
}

.content {
  position: relative;
  z-index: 1;
}

.code {
  font-size: clamp(72px, 15vw, 120px);
  font-weight: 800;
  line-height: 1;
  background: linear-gradient(135deg, var(--th-gold-400), var(--th-gold-300));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 16px;
}

h1 {
  margin: 0 0 12px;
  font-size: 24px;
  font-weight: 600;
  color: #fff;
}

p {
  margin: 0 0 28px;
  color: rgba(255, 255, 255, 0.65);
  font-size: 15px;
}
</style>
