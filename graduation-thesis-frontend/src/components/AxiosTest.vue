<template>
  <div>
    <h2>Axios 基础测试</h2>
    <button @click="testImport">测试 Axios 导入</button>
    <p>状态: {{ status }}</p>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';

const status = ref('等待测试');

const testImport = async () => {
  try {
    console.log('1. 开始导入 axios...');
    
    // 方法1：直接导入
    const axios = await import('axios');
    console.log('✅ Axios 导入成功:', axios.default.VERSION);
    status.value = `Axios 导入成功，版本: ${axios.default.VERSION}`;
    
    // 方法2：测试你的 request 实例
    console.log('2. 测试 request 实例...');
    const requestModule = await import('@/utils/request');
    console.log('✅ Request 模块导入成功:', requestModule.default);
    status.value += ' | Request 模块导入成功';
    
  } catch (error: any) {
    console.error('❌ 导入失败:', error);
    status.value = `导入失败: ${error.message}`;
  }
};
</script>
