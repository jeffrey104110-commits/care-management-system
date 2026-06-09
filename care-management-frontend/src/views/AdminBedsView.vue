<template>
  <div class="dashboard-container">
    <header class="dashboard-header">
      <div class="user-info">
        <span class="role-badge">{{ currentUser.role }}</span>
        <h3>{{ currentUser.realName }}，歡迎回來 (管理員後台)</h3>
      </div>
      <button class="btn-logout" @click="handleLogout">登出系統</button>
    </header>

    <main class="dashboard-content">
      <section class="admission-section">
        <div class="form-title">📝 辦理長者入住登記</div>
        <div class="admission-form">
          <input v-model="elderlyForm.name" type="text" placeholder="長者姓名" />
          <select v-model="elderlyForm.gender">
            <option value="">選擇性別</option>
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
          <input v-model="elderlyForm.birthDate" type="date" placeholder="出生日期" />
          <input v-model="elderlyForm.idCardNumber" type="text" placeholder="身分證字號" />
          <input v-model="elderlyForm.familyUserId" type="number" placeholder="家屬使用者 ID" />
          <input v-model="elderlyForm.bedId" type="number" placeholder="分配床位 ID" />
          <input v-model="elderlyForm.medicalHistory" type="text" placeholder="病史備註" class="full-width" />
          <button class="btn-submit" @click="handleAdmission">確認辦理入住</button>
        </div>
        <div v-if="admissionMessage" :class="['form-alert', isAdmissionSuccess ? 'alert-success' : 'alert-error']">
          {{ admissionMessage }}
        </div>
      </section>

      <section class="appointments-section">
        <div class="section-title">
          <h2>📅 家屬探視預約審批中心</h2>
          <p>即時審核家屬提交的到訪排班預約</p>
        </div>

        <div v-if="appointments.length === 0" class="no-data">
          目前暫無任何預約紀錄
        </div>

        <div v-else class="appointment-table-wrapper">
          <table class="appointment-table">
            <thead>
              <tr>
                <th>預約單編號</th>
                <th>預約家屬</th>
                <th>探視長者</th>
                <th>預約日期</th>
                <th>時段</th>
                <th>探視目的說明</th>
                <th>目前狀態</th>
                <th>審批決策</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="appt in appointments" :key="appt.id">
                <td># {{ appt.id }}</td>
                <td>{{ appt.familyUser?.realName || '未知家屬' }} (ID: {{ appt.familyUser?.id }})</td>
                <td>{{ appt.elderly?.name || '未知長者' }}</td>
                <td>{{ appt.apptDate }}</td>
                <td>
                  <span :class="['slot-tag', appt.timeSlot]">
                    {{ appt.timeSlot === 'MORNING' ? '☀️ 上午' : appt.timeSlot === 'AFTERNOON' ? '⛅ 下午' : '🌙 晚上' }}
                  </span>
                </td>
                <td class="purpose-text">{{ appt.purpose || '未填寫' }}</td>
                <td>
                  <span :class="['status-text', appt.status.toLowerCase()]">
                    {{ appt.status === 'PENDING' ? '⏳ 待審核' : appt.status === 'APPROVED' ? '✅ 已核准' : '❌ 已拒絕' }}
                  </span>
                </td>
                <td>
                  <div v-if="appt.status === 'PENDING'" class="action-buttons">
                    <button class="btn-approve" @click="handleApprove(appt.id, 'APPROVED')">核准</button>
                    <button class="btn-reject" @click="handleApprove(appt.id, 'REJECTED')">拒絕</button>
                  </div>
                  <span v-else class="text-muted">已結案</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section>
        <div class="section-title">
          <h2>🛏️ 實時床位狀態儀表板</h2>
          <p>即時監控中心床位佔用情況</p>
        </div>
        <div class="beds-grid">
          <div v-for="bed in beds" :key="bed.id" :class="['bed-card', bed.isOccupied ? 'bed-occupied' : 'bed-empty']">
            <span class="bed-id-tag">ID: {{ bed.id }}</span>
            <div class="bed-icon">{{ bed.isOccupied ? '🛌' : '🛏️' }}</div>
            <div class="bed-info">
              <div class="room-number">{{ bed.roomNumber }} 房</div>
              <div class="bed-number">{{ bed.bedNumber }} 床</div>
            </div>
            <div class="status-badge">{{ bed.isOccupied ? '已入住' : '空置中' }}</div>
            <div class="bed-note">{{ bed.note || '無備註' }}</div>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const currentUser = ref({ realName: '', role: '' })
const beds = ref([])
const appointments = ref([]) // 儲存預約單清單

const elderlyForm = ref({ name: '', gender: '', birthDate: '', idCardNumber: '', medicalHistory: '', familyUserId: '', bedId: '' })
const admissionMessage = ref('')
const isAdmissionSuccess = ref(false)

onMounted(() => {
  const savedUser = localStorage.getItem('user')
  if (!savedUser) { router.push('/login'); return }

  const user = JSON.parse(savedUser)
  // 🛡️ 權限安全鎖：如果是非管理員(如家屬)想硬闖管理員後台，直接將他遣返回家屬專區路徑！
  if (user.role !== 'ADMIN') {
    router.push('/family/dashboard')
    return
  }

  currentUser.value = user
  fetchBedsData()
  fetchAppointmentsData() // 同步抓取預約清單
})

const fetchBedsData = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/beds')
    beds.value = response.data
  } catch (error) { console.error('撈取床位失敗:', error) }
}

// 🎯 新增：撈取所有家屬預約
const fetchAppointmentsData = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/appointments')
    appointments.value = response.data
  } catch (error) { console.error('撈取預約單失敗:', error) }
}

// 🎯 新增：處理林主任點擊審核核准/拒絕
const handleApprove = async (id, statusDecision) => {
  try {
    await axios.put(`http://localhost:8080/api/appointments/${id}/status`, {
      status: statusDecision
    })
    // 審核完畢後，即時重刷列表刷新最新狀態
    fetchAppointmentsData()
  } catch (error) {
    alert('審批動作失敗，請確認後端是否異常')
  }
}

const handleAdmission = async () => {
  const f = elderlyForm.value
  if (!f.name || !f.gender || !f.birthDate || !f.idCardNumber || !f.familyUserId || !f.bedId) {
    admissionMessage.value = '請填寫所有必填欄位！'; isAdmissionSuccess.value = false; return
  }
  try {
    admissionMessage.value = '正在通報後端辦理中...'
    await axios.post('http://localhost:8080/api/elderly/admission', {
      name: f.name, gender: f.gender, birthDate: f.birthDate, idCardNumber: f.idCardNumber,
      medicalHistory: f.medicalHistory, familyUserId: parseInt(f.familyUserId), bedId: parseInt(f.bedId)
    })
    isAdmissionSuccess.value = true
    admissionMessage.value = `🎉 成功辦理長者 [${f.name}] 入住！`
    elderlyForm.value = { name: '', gender: '', birthDate: '', idCardNumber: '', medicalHistory: '', familyUserId: '', bedId: '' }
    fetchBedsData()
  } catch (error) {
    isAdmissionSuccess.value = false
    admissionMessage.value = '辦理失敗：' + (error.response?.data || '伺服器連線異常')
  }
}

const handleLogout = () => { localStorage.removeItem('user'); router.push('/login') }
</script>

<style scoped>
/* 原有樣式保持 */
.dashboard-header { background: white; padding: 15px 40px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.user-info { display: flex; align-items: center; gap: 12px; }
.user-info h3 { margin: 0; color: #2c3e50; }
.role-badge { background: #e8f4fd; color: #3498db; padding: 4px 10px; border-radius: 20px; font-size: 12px; font-weight: bold; }
.btn-logout { background: none; border: 1px solid #c0392b; color: #c0392b; padding: 8px 16px; border-radius: 6px; cursor: pointer; font-weight: bold; }
.btn-logout:hover { background: #c0392b; color: white; }
.dashboard-content { padding: 30px; max-width: 1200px; margin: 0 auto; }
.admission-section { background: white; padding: 30px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.03); margin-bottom: 40px; }
.form-title { font-size: 18px; font-weight: bold; color: #2c3e50; margin-bottom: 20px; border-bottom: 2px solid #ecf0f1; padding-bottom: 10px; }
.admission-form { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; }
.admission-form .full-width { grid-column: span 2; }
input, select { width: 100%; padding: 12px; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box; font-size: 15px; background: white; color: #333 !important; }
.btn-submit { grid-column: span 1; background-color: #3498db; color: white; border: none; border-radius: 6px; font-weight: bold; cursor: pointer; font-size: 15px; padding: 12px; }
.form-alert { margin-top: 15px; padding: 12px; border-radius: 6px; font-weight: bold; text-align: center; }
.alert-success { background-color: #e8f8f5; color: #27ae60; }
.alert-error { background-color: #fdedec; color: #e74c3c; }

/* 📅 預約表格專用樣式 */
.appointments-section { background: white; padding: 30px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.03); margin-bottom: 40px; }
.appointment-table-wrapper { overflow-x: auto; margin-top: 15px; }
.appointment-table { width: 100%; border-collapse: collapse; text-align: left; font-size: 14px; }
.appointment-table th, .appointment-table td { padding: 14px; border-bottom: 1px solid #edf2f7; }
.appointment-table th { background-color: #f7fafc; color: #4a5568; font-weight: bold; }
.purpose-text { color: #4a5568; max-width: 200px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.slot-tag { padding: 4px 8px; border-radius: 4px; font-size: 12px; font-weight: bold; }
.slot-tag.MORNING { background: #fef3c7; color: #d97706; }
.slot-tag.AFTERNOON { background: #e0f2fe; color: #0369a1; }
.slot-tag.EVENIG { background: #f3e8ff; color: #6b21a8; }
.status-text { font-weight: bold; font-size: 13px; }
.status-text.pending { color: #d97706; }
.status-text.approved { color: #16a34a; }
.status-text.rejected { color: #dc2626; }
.action-buttons { display: flex; gap: 8px; }
.btn-approve { background: #16a34a; color: white; border: none; padding: 6px 12px; border-radius: 4px; cursor: pointer; font-weight: bold; font-size: 12px; }
.btn-reject { background: #dc2626; color: white; border: none; padding: 6px 12px; border-radius: 4px; cursor: pointer; font-weight: bold; font-size: 12px; }
.no-data { text-align: center; padding: 40px; color: #a0aec0; font-weight: bold; }
.text-muted { color: #a0aec0; font-size: 12px; }

/* 床位樣式 */
.section-title { margin-bottom: 20px; }
.section-title h2 { color: #2c3e50; margin: 0; }
.section-title p { color: #7f8c8d; font-size: 14px; margin: 5px 0 0 0; }
.beds-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(250px, 1fr)); gap: 20px; }
.bed-card { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 4px 12px rgba(0,0,0,0.03); display: flex; flex-direction: column; position: relative; border-left: 6px solid #ccc; }
.bed-id-tag { position: absolute; top: 10px; left: 15px; font-size: 11px; background: #f2f4f4; padding: 2px 6px; border-radius: 4px; color: #7f8c8d; font-weight: bold; }
.bed-empty { border-left-color: #2ecc71; }
.bed-empty .status-badge { background: #e8f8f5; color: #2ecc71; }
.bed-occupied { border-left-color: #e74c3c; }
.bed-occupied .status-badge { background: #fdedec; color: #e74c3c; }
.bed-icon { font-size: 28px; margin: 15px 0 5px 0; }
.room-number { font-size: 18px; font-weight: bold; color: #2c3e50; }
.bed-number { font-size: 14px; color: #7f8c8d; }
.status-badge { position: absolute; top: 20px; right: 20px; padding: 4px 10px; border-radius: 30px; font-size: 12px; font-weight: bold; }
.bed-note { margin-top: 12px; padding-top: 12px; border-top: 1px solid #f2f2f2; font-size: 12px; color: #95a5a6; }
</style>

