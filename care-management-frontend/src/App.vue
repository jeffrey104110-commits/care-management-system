<template>
  <router-view />
</template>

<style>
/* 移除強制 height: 100%，改用 min-height 讓它可以隨內容無限向下延伸 */
html, body, #app {
  margin: 0;
  padding: 0;
  width: 100%;
  min-height: 100vh; /* 確保內容少時撐滿一頁，內容多時自動向下推 */
  background-color: #f4f6f9;
  font-family: 'PingFang TC', sans-serif;
}

/* 確保不出現奇怪的左右橫向滾動條 */
body {
  overflow-x: hidden;
  background-color: #f4f6f9; /* 雙重保險：讓 body 底色徹底一致 */
}
</style>

