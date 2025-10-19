<template>
  <div class="job-detail">
    <h1>职位详情</h1>
    <p>当前职位ID：{{ id }}</p>
    <!-- 路由传的id会通过props接收 -->
  </div>
</template>
<script>
export default {
  name: "JobDetailPage",
  props: ["id"], // 接收路由动态参数id（路由配置中已设props: true）
};
</script>
<style scoped>
.job-detail {
  padding: 20px;
}
</style>
