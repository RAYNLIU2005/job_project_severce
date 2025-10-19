<template>
  <div class="job-list">
    <h1>职位列表</h1>
    <!-- 后续会在这里循环渲染职位卡片 -->
    <div class="job-item">示例职位：前端开发工程师 - 15k-25k</div>
  </div>
</template>
<script>
export default { name: "JobListPage" };
</script>
<style scoped>
.job-list {
  padding: 20px;
}
.job-item {
  margin: 10px 0;
  padding: 10px;
  border: 1px solid #eee;
}
</style>
