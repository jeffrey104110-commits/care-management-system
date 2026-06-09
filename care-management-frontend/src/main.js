import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router' // ✨ 新增這行：引入路由

const app = createApp(App)

app.use(router) // ✨ 新增這行：讓全專案啟用路由系統

app.mount('#app')

