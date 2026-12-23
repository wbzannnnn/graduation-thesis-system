<template>
  <div class="click-test-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>悬浮浮动效果演示</h2>
      <p>鼠标悬浮到下方卡片上，体验浮动交互效果</p>
    </div>

    <!-- 浮动卡片容器 -->
    <div class="card-container">
      <!-- 基础浮动卡片 -->
      <div class="float-card basic-card" @mouseenter="handleCardHover(1)" @mouseleave="handleCardLeave(1)">
        <div class="card-icon">🎨</div>
        <h3>基础浮动卡片</h3>
        <p>鼠标悬浮时上浮 + 阴影增强</p>
      </div>

      <!-- 渐变浮动卡片 -->
      <div class="float-card gradient-card" @mouseenter="handleCardHover(2)" @mouseleave="handleCardLeave(2)">
        <div class="card-icon">🌈</div>
        <h3>渐变浮动卡片</h3>
        <p>上浮 + 渐变背景 + 旋转微动画</p>
      </div>

      <!-- 弹性浮动卡片 -->
      <div class="float-card elastic-card" @mouseenter="handleCardHover(3)" @mouseleave="handleCardLeave(3)">
        <div class="card-icon">🌀</div>
        <h3>弹性浮动卡片</h3>
        <p>弹性缓动 + 缩放 + 颜色变化</p>
      </div>
    </div>

    <!-- 悬浮按钮演示 -->
    <div class="button-demo">
      <h3>悬浮按钮效果</h3>
      <el-button class="float-btn" type="primary">
        <el-icon><ArrowUp /></el-icon>
        悬浮上浮按钮
      </el-button>
      <el-button class="float-btn outline-btn" type="default">
        <el-icon><Star /></el-icon>
        轮廓浮动按钮
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ArrowUp, Star } from '@element-plus/icons-vue'

// 卡片悬浮状态
const cardStates = ref<Record<number, boolean>>({
  1: false,
  2: false,
  3: false
})

// 卡片悬浮处理
const handleCardHover = (cardId: number) => {
  cardStates.value[cardId] = true
}

// 卡片离开处理
const handleCardLeave = (cardId: number) => {
  cardStates.value[cardId] = false
}
</script>

<style scoped>
  /* 页面基础样式 */
  .click-test-page {
    min-height: 100vh;
    padding: 40px 20px;
    background-color: #f5f7fa;
    font-family: 'Microsoft Yahei', sans-serif;
  }

  .page-header {
    text-align: center;
    margin-bottom: 40px;
    color: #333;
  }

    .page-header h2 {
      font-size: 28px;
      margin-bottom: 10px;
      background: linear-gradient(45deg, #6aa1e0, #77ca4a);
      background-clip: text;
      -webkit-background-clip: text;
      color: transparent;
    }

    .page-header p {
      color: #666;
      font-size: 16px;
    }

  /* 卡片容器 */
  .card-container {
    display: flex;
    justify-content: center;
    gap: 30px;
    flex-wrap: wrap;
    margin-bottom: 60px;
  }

  /* 浮动卡片基础样式 */
  .float-card {
    width: 280px;
    padding: 30px 20px;
    background: #fff;
    border-radius: 12px;
    text-align: center;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    /* 基础过渡：所有变化0.3s完成，ease-out缓动更自然 */
    transition: all 0.3s ease-out;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }

    /* 鼠标悬浮基础效果：上浮 + 阴影增强 */
    .float-card:hover {
      transform: translateY(-10px);
      box-shadow: 0 12px 20px rgba(0, 0, 0, 0.12);
    }

  /* 卡片图标 */
  .card-icon {
    font-size: 48px;
    margin-bottom: 15px;
    display: block;
  }

  .float-card h3 {
    font-size: 20px;
    margin-bottom: 10px;
    color: #333;
  }

  .float-card p {
    color: #666;
    font-size: 14px;
    line-height: 1.5;
  }

  /* 渐变卡片特殊样式 */
  .gradient-card {
    background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  }

    .gradient-card:hover {
      /* 悬浮时额外加一点旋转 */
      transform: translateY(-10px) rotate(1deg);
      background: linear-gradient(135deg, #6aa1e020 0%, #77ca4a20 100%);
    }

  /* 弹性卡片特殊样式 */
  .elastic-card {
    /* 弹性缓动：先快后慢再回弹一点，更有弹性感 */
    transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  }

    .elastic-card:hover {
      transform: translateY(-12px) scale(1.03);
      background-color: #6aa1e008;
      border: 1px solid #6aa1e020;
    }

  /* 按钮演示区域 */
  .button-demo {
    text-align: center;
    margin-top: 20px;
  }

    .button-demo h3 {
      font-size: 20px;
      color: #333;
      margin-bottom: 20px;
    }

  /* 浮动按钮样式 */
  .float-btn {
    padding: 12px 30px;
    margin: 0 10px;
    border-radius: 8px;
    font-size: 16px;
    /* 按钮浮动过渡 */
    transition: all 0.3s ease-out;
    position: relative;
    overflow: hidden;
  }

    .float-btn:hover {
      transform: translateY(-5px);
      box-shadow: 0 8px 15px rgba(106, 161, 224, 0.2);
    }

  /* 轮廓按钮特殊样式 */
  .outline-btn {
    border: 2px solid #6aa1e0;
    color: #6aa1e0;
    background: transparent;
  }

    .outline-btn:hover {
      background-color: #6aa1e0;
      color: white;
    }
</style>
