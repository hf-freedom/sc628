<template>
  <div id="app">
    <el-container style="height: 100vh;">
      <el-header style="background: #409EFF; color: white; font-size: 24px; line-height: 60px; padding: 0 20px;">
        内容审核发布系统
      </el-header>
      <el-container>
        <el-aside width="200px" style="background: #f5f5f5;">
          <el-menu :default-active="$route.path" router mode="vertical">
            <el-menu-item index="/">
              <i class="el-icon-s-home"></i>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/submit">
              <i class="el-icon-edit"></i>
              <span>提交内容</span>
            </el-menu-item>
            <el-menu-item index="/audit">
              <i class="el-icon-document-checked"></i>
              <span>内容审核</span>
            </el-menu-item>
            <el-menu-item index="/publish">
              <i class="el-icon-upload2"></i>
              <span>内容发布</span>
            </el-menu-item>
            <el-menu-item index="/report">
              <i class="el-icon-warning"></i>
              <span>举报管理</span>
            </el-menu-item>
            <el-menu-item index="/statistics">
              <i class="el-icon-data-analysis"></i>
              <span>统计分析</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main style="background: #fff; padding: 20px;">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}
</style>
