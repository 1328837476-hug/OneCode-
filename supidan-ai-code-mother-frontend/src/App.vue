<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'
</script>

<template>
  <BasicLayout>
    <RouterView />
  </BasicLayout>
</template>

<style>
html,
body,
#app {
  height: 100%;
}

body {
  margin: 0;
}
</style>
