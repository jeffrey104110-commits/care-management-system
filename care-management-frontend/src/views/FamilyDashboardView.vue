<template>
  <div class="dashboard-container">
    <header class="dashboard-header">
      <div class="user-info">
        <span class="role-badge family">🏠 {{ currentUser.role === 'FAMILY' ? '尊榮家屬' : currentUser.role }}</span>
        <h3>{{ currentUser.realName }} 大德，阿彌陀佛</h3>
      </div>
      <button class="btn-logout" @click="handleLogout">登出系統</button>
    </header>

    <main class="dashboard-content">
      <div class="welcome-banner">
        <h2>🌸 線上家屬慈愛服務平台</h2>
        <p>隨時掌握至親入住現況，輕鬆安排線上探視登記，讓愛與關懷零距離。</p>
      </div>

      <div class="two-column-layout">
        <section class="form-section">
          <div class="section-title-box">📝 新增探視預約登記</div>
          <div class="appointment-form">
            <div class="form-item">
              <label>親人長者編號 (Elderly ID)：</label>
              <input v-model="form.elderlyId" type="number" placeholder="例如: 1 (可在林主任後台查看)" />
            </div>

            <div class="form-item">
              <label>預定探視日期：</label>
              <input v-model="form.apptDate" type="date" :min="todayDate" />
            </div>

            <div class="form-item">
              <label>期望探視時段：</label>
              <select v-model="form.timeSlot">
                <option value="">請選擇時段</option>
                <option value="MORNING">☀️ 上午時段 (09:00 - 11:30)</option>
                <option value="AFTERNOON">⛅ 下午時段 (14:00 - 16:30)</option>
                <option value="EVENING">🌙 晚上時段 (18:30 - 20:30)</option>
              </select>
            </div>

            <div class="form-item">
              <label>探視目的與關懷備註：</label>
              <input v-model="form.purpose" type="text" placeholder="例如：帶長者最愛吃的素食水果、慶生" />
            </div>

            <button class="btn-submit-appt" @click="handleSubmitAppt" :disabled="isSubmitting">
              {{ isSubmitting ? '正在為您送出預約...' : '提交探視預約單' }}
            </button>
          </div>

          <div v-if="hintMessage" :class="['form-alert', isSuccess ? 'alert-success' : 'alert-error']">
            {{ hintMessage }}
          </div>
        </section>

        <section class="history-section">
          <div class="section-title-box">📋 我們的探視預約進度紀錄</div>

          <div v-if="myAppointments.length === 0" class="empty-list">
            🌱 尚無提交過的預約單紀錄，歡迎從左側填寫首次預約。
          </div>

          <div v-else class="appt-cards-list">
            <div v-for="appt in myAppointments" :key="appt.id" class="appt-mini-card">
              <div class="card-top">
                <span class="appt-id">預約單 #{{ appt.id }}</span>
                <span :class="['badge-status', appt.status.toLowerCase()]">
                  {{ appt.status === 'PENDING' ? '⏳ 待審核' : appt.status === 'APPROVED' ? '✅ 已准許' : '❌ 未核准' }}
                </span>
              </div>
              <div class="card-body">
                <p><strong>關懷長者：</strong> {{ appt.elderly?.name || '親人 (ID: '+appt.elderly?.id+')' }}</p>
                <p><strong>預約時間：</strong> {{ appt.apptDate }} ({{ appt.timeSlot === 'MORNING' ? '上午' : appt.timeSlot === 'AFTERNOON' ? '下午' : '晚上' }})</p>
                <p><strong>說明事項：</strong> <span class="text-gray">{{ appt.purpose || '未備註' }}</span></p>
              </div>
            </div>
          </div>
        </section>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const currentUser = ref({ id: null, realName: '', role: '' })
const myAppointments = ref([])
const isSubmitting = ref(false)
const hintMessage = ref('')
const isSuccess = ref(false)

const todayDate = ref(new Date().toISOString().split('T')[0])
const form = ref({ elderlyId: '', apptDate: '', timeSlot: '', purpose: '' })

onMounted(() => {
  const savedUser = localStorage.getItem('user')
  if (!savedUser) { router.push('/login'); return }

  const user = JSON.parse(savedUser)
  if (user.role !== 'FAMILY') {
    router.push('/admin/beds')
    return
  }

  // 小提示：若登入成功時後端未指定特定家屬 ID，我們預設賦予一個虛擬 ID「2」進行關聯功能測試！
  currentUser.value = {
    id: user.id || 2,
    realName: user.realName,
    role: user.role
  }

  fetchMyAppointments()
})

const fetchMyAppointments = async () => {
  try {
    const response = await axios.get(`http://localhost:8080/api/appointments/family/${currentUser.value.id}`)
    myAppointments.value = response.data
  } catch (error) {
    console.error('撈取個人預約失敗:', error)
  }
}

const handleSubmitAppt = async () => {
  const f = form.value
  if (!f.elderlyId || !f.apptDate || !f.timeSlot) {
    hintMessage.value = '請完整選取探視長者 ID、日期與期望時段！'
    isSuccess.value = false
    return
  }

  isSubmitting.value = true
  hintMessage.value = ''

  try {
    await axios.post('http://localhost:8080/api/appointments', {
      familyUserId: currentUser.value.id,
      elderlyId: parseInt(f.elderlyId),
      apptDate: f.apptDate,
      timeSlot: f.timeSlot,
      purpose: f.purpose
    })

    isSuccess.value = true
    hintMessage.value = '🎉 預約單提交成功！已進入中心審核排班佇列。'
    form.value = { elderlyId: '', apptDate: '', timeSlot: '', purpose: '' }
    fetchMyAppointments()
  } catch (error) {
    isSuccess.value = false
    console.error("🔴 提交預約攔截到錯誤對象:", error);

    // 🎯 全端異常診斷機制：精準顯示後端拋出的原因，拒絕吞噬錯誤
    if (error.response && error.response.data) {
      if (error.response.data.message) {
        hintMessage.value = '⚠️ 預約失敗：' + error.response.data.message;
      } else if (typeof error.response.data === 'string') {
        hintMessage.value = '⚠️ 預約拒絕：' + error.response.data;
      } else {
        hintMessage.value = '⚠️ 系統判斷衝突，HTTP代碼：' + error.response.status;
      }
    } else {
      hintMessage.value = '⚠️ 網路通訊失敗，請確認後端應用程式是否正常啟動！';
    }
  } finally {
    isSubmitting.value = false
  }
}

const handleLogout = () => { localStorage.removeItem('user'); router.push('/login') }
</script>

<style scoped>
.dashboard-header { background: white; padding: 15px 40px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.user-info { display: flex; align-items: center; gap: 12px; }
.user-info h3 { margin: 0; color: #2c3e50; }
.role-badge.family { background: #eafaf1; color: #2ecc71; padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: bold; }
.btn-logout { background: none; border: 1px solid #c0392b; color: #c0392b; padding: 8px 16px; border-radius: 6px; cursor: pointer; font-weight: bold; }
.btn-logout:hover { background: #c0392b; color: white; }

.dashboard-content { padding: 30px; max-width: 1200px; margin: 0 auto; }
.welcome-banner { background: linear-gradient(135deg, #e8f8f5 0%, #eaf2f8 100%); padding: 25px; border-radius: 12px; margin-bottom: 30px; border-left: 5px solid #2ecc71; }
.welcome-banner h2 { margin: 0; color: #16a085; font-size: 22px; }
.welcome-banner p { margin: 8px 0 0 0; color: #7f8c8d; font-size: 14px; }

.two-column-layout { display: flex; flex-direction: row; gap: 30px; align-items: flex-start; }
@media (max-width: 800px) { .two-column-layout { flex-direction: column; } }

.form-section, .history-section { background: white; padding: 25px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.03); flex: 1; width: 100%; }
.section-title-box { font-size: 16px; font-weight: bold; color: #2c3e50; padding-bottom: 12px; margin-bottom: 20px; border-bottom: 2px solid #f1f2f6; }

.form-item { margin-bottom: 15px; }
.form-item label { display: block; font-size: 14px; font-weight: bold; color: #34495e; margin-bottom: 6px; }
input, select { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box; font-size: 14px; background: white; color: #333 !important; }

.btn-submit-appt { width: 100%; padding: 14px; background-color: #27ae60; color: white; border: none; border-radius: 6px; font-size: 15px; cursor: pointer; font-weight: bold; margin-top: 10px; }
.btn-submit-appt:hover { background-color: #219653; }
.btn-submit-appt:disabled { background-color: #bdc3c7; }

.form-alert { margin-top: 15px; padding: 12px; border-radius: 6px; font-weight: bold; text-align: center; font-size: 13px; }
.alert-success { background-color: #e8f8f5; color: #27ae60; }
.alert-error { background-color: #fdedec; color: #e74c3c; }

.empty-list { text-align: center; padding: 40px; color: #95a5a6; font-size: 14px; line-height: 1.6; }
.appt-cards-list { display: flex; flex-direction: column; gap: 15px; max-height: 500px; overflow-y: auto; padding-right: 5px; }
.appt-mini-card { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 16px; }
.card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; border-bottom: 1px dashed #e2e8f0; padding-bottom: 8px; }
.appt-id { font-weight: bold; color: #64748b; font-size: 13px; }
.badge-status { font-size: 12px; font-weight: bold; padding: 3px 8px; border-radius: 12px; }
.badge-status.pending { background: #fef3c7; color: #d97706; }
.badge-status.approved { background: #dcfce7; color: #16a34a; }
.badge-status.rejected { background: #fee2e2; color: #dc2626; }
.card-body p { margin: 5px 0; font-size: 13px; color: #334155; }
.text-gray { color: #64748b; }
</style>