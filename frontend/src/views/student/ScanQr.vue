<template>
    <div class="scan-container">
        <div class="scan-header">
            <el-button text class="back-btn" @click="$router.push('/dashboard')">&lt; 返回</el-button>
            <h2>📷 扫码签到</h2>
        </div>

        <div class="scan-card">
            <div class="scanner-wrapper">
                <video ref="videoRef" v-show="cameraOn" :class="{ hidden: !cameraOn }" autoplay playsinline></video>
                <canvas ref="canvasRef" style="display:none"></canvas>

                <div v-if="!cameraOn" class="camera-placeholder">
                    <div class="scan-frame-icon">📷</div>
                    <p>点击下方按钮开启摄像头扫码</p>
                    <p class="scan-hint">或将座位二维码图片拖动到此处</p>

                    <div class="manual-input-area">
                        <el-divider>或手动输入</el-divider>
                        <el-input v-model="manualInput" placeholder="输入座位编号（如 A-01-01）" size="large" clearable
                            style="width:280px" @keyup.enter="handleManualScan" />
                        <el-button type="primary" size="large" style="margin-top:10px;width:280px"
                            @click="handleManualScan" :disabled="!manualInput">模拟扫码</el-button>
                    </div>
                </div>

                <div v-if="cameraOn && !scanned" class="scan-overlay">
                    <div class="scan-frame">
                        <div class="scan-line"></div>
                    </div>
                    <p class="scan-tip">将二维码对准扫描框</p>
                    <el-button size="small" @click="stopCamera">关闭摄像头</el-button>
                </div>
            </div>

            <div v-if="scanned" class="scan-result">
                <div class="result-icon">✅</div>
                <h3>识别成功！</h3>
                <div class="result-info">
                    <div class="info-row">
                        <span class="info-label">座位</span>
                        <span class="info-value">{{ scanResult.seatNumber || '--' }}</span>
                    </div>
                    <div class="info-row">
                        <span class="info-label">自习室</span>
                        <span class="info-value">{{ scanResult.roomName || '--' }}</span>
                    </div>
                    <div class="info-row">
                        <span class="info-label">状态</span>
                        <el-tag :type="scanResult.status === 1 ? 'success' : 'info'" size="small">
                            {{ scanResult.status === 1 ? '可签到' : '已处理' }}
                        </el-tag>
                    </div>
                </div>
                <el-button v-if="canCheckIn" type="success" size="large" class="checkin-btn"
                    @click="handleCheckIn" :loading="checkingIn">
                    ✅ 确认签到
                </el-button>
                <el-button v-else type="info" size="large" disabled class="checkin-btn">
                    无需签到
                </el-button>
                <el-button text style="margin-top:8px" @click="resetScan">重新扫码</el-button>
            </div>
        </div>

        <div class="scan-tips card">
            <h4>💡 演示说明</h4>
            <p>1. 点击「开启摄像头」扫描座位二维码即可签到</p>
            <p>2. 也可手动输入 <strong>座位编号</strong> 模拟扫码</p>
            <p>3. 签到的前提是你已经预约了该座位</p>
            <p>4. 部署后二维码可打印张贴在座位上，手机扫码即可签到</p>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getRooms, getRoomSeats, getMyReservations, checkIn } from '@/api/index2.js'
import jsQR from 'jsqr'

const videoRef = ref(null)
const canvasRef = ref(null)
const cameraOn = ref(false)
const scanned = ref(false)
const scanResult = ref({})
const canCheckIn = ref(false)
const checkingIn = ref(false)
const manualInput = ref('')

let stream = null
let animationId = null
let allSeats = []
let allRooms = []
let myReservations = []

onMounted(async () => {
    const [roomsRes, reservationsRes] = await Promise.all([getRooms(), getMyReservations()])
    allRooms = roomsRes.data
    myReservations = reservationsRes.data || []

    const seatPromises = allRooms.map(r => getRoomSeats(r.id))
    const seatResults = await Promise.all(seatPromises)
    seatResults.forEach(sr => { allSeats = allSeats.concat(sr.data) })
})

onUnmounted(() => {
    stopCamera()
})

async function startCamera() {
    try {
        stream = await navigator.mediaDevices.getUserMedia({
            video: { facingMode: 'environment', width: 640, height: 480 }
        })
        if (videoRef.value) {
            videoRef.value.srcObject = stream
            cameraOn.value = true
            scanLoop()
        }
    } catch {
        ElMessage.warning('无法开启摄像头，请使用手动输入方式')
    }
}

function stopCamera() {
    if (animationId) { cancelAnimationFrame(animationId); animationId = null }
    if (stream) {
        stream.getTracks().forEach(t => t.stop())
        stream = null
    }
    cameraOn.value = false
}

function scanLoop() {
    if (!cameraOn.value || scanned.value) return
    const video = videoRef.value
    const canvas = canvasRef.value
    if (!video || !canvas || video.readyState !== video.HAVE_ENOUGH_DATA) {
        animationId = requestAnimationFrame(scanLoop)
        return
    }

    canvas.width = video.videoWidth
    canvas.height = video.videoHeight
    const ctx = canvas.getContext('2d')
    ctx.drawImage(video, 0, 0, canvas.width, canvas.height)

    const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height)
    const code = jsQR(imageData.data, imageData.width, imageData.height)

    if (code) {
        processScanResult(code.data)
        return
    }

    animationId = requestAnimationFrame(scanLoop)
}

function processScanResult(content) {
    stopCamera()

    let seatId = null
    const match = content.match(/seat:\/\/(\d+)/)
    if (match) {
        seatId = parseInt(match[1])
    } else {
        const seat = allSeats.find(s => s.seatNumber === content.trim())
        if (seat) seatId = seat.id
    }

    if (!seatId) {
        scanned.value = true
        scanResult.value = { error: true, message: '未能识别有效的座位二维码' }
        return
    }

    const seat = allSeats.find(s => s.id === seatId)
    const room = allRooms.find(r => r.id === seat?.roomId)
    const reservation = myReservations.find(r =>
        r.seatId === seatId &&
        [1, 2].includes(r.status)
    )

    scanResult.value = {
        seatId,
        seatNumber: seat?.seatNumber || content,
        roomName: room?.roomName || '--',
        reservationId: reservation?.id,
        status: reservation ? 1 : 0,
        error: false
    }
    canCheckIn.value = !!reservation
    scanned.value = true
}

async function handleManualScan() {
    if (!manualInput.value) return
    processScanResult(manualInput.value.trim())
}

async function handleCheckIn() {
    if (!scanResult.value.reservationId) return
    checkingIn.value = true
    try {
        await checkIn(scanResult.value.reservationId)
        ElMessage.success(`签到成功！座位 ${scanResult.value.seatNumber}`)
        scanResult.value.status = 2
        canCheckIn.value = false
    } finally {
        checkingIn.value = false
    }
}

function resetScan() {
    scanned.value = false
    scanResult.value = {}
    canCheckIn.value = false
    manualInput.value = ''
}
</script>

<style scoped>
.scan-container {
    max-width: 600px;
    margin: 0 auto;
    padding: 20px;
}
.scan-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
}
.scan-header h2 { font-size: 20px; margin: 0; }
.back-btn { font-size: 14px; color: #718096; }

.scan-card {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    border: 1px solid #E2E8F0;
    box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.scanner-wrapper {
    position: relative;
    min-height: 360px;
    background: #1A202C;
    display: flex;
    align-items: center;
    justify-content: center;
}
.scanner-wrapper video {
    width: 100%;
    max-height: 420px;
    object-fit: cover;
}

.camera-placeholder {
    text-align: center;
    padding: 40px 20px;
    color: #fff;
}
.scan-frame-icon { font-size: 60px; margin-bottom: 12px; opacity: 0.6; }
.camera-placeholder p { font-size: 14px; opacity: 0.7; margin-bottom: 4px; }
.scan-hint { font-size: 12px; opacity: 0.5; }

.manual-input-area {
    margin-top: 20px;
    background: rgba(255,255,255,0.08);
    border-radius: 10px;
    padding: 16px;
}
.manual-input-area .el-divider { border-color: rgba(255,255,255,0.15); }

.scan-overlay {
    position: absolute;
    inset: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
}
.scan-frame {
    width: 200px;
    height: 200px;
    border: 2px solid rgba(82, 183, 136, 0.8);
    border-radius: 12px;
    position: relative;
    overflow: hidden;
}
.scan-line {
    position: absolute;
    left: 0;
    right: 0;
    height: 2px;
    background: #52B788;
    animation: scanMove 2s ease-in-out infinite;
    box-shadow: 0 0 12px rgba(82, 183, 136, 0.5);
}
@keyframes scanMove {
    0%, 100% { top: 10%; }
    50% { top: 90%; }
}
.scan-tip { color: #fff; font-size: 13px; margin-top: 16px; opacity: 0.8; }

.scan-result {
    padding: 32px;
    text-align: center;
}
.result-icon { font-size: 48px; margin-bottom: 8px; }
.scan-result h3 { font-size: 18px; color: #2D3748; margin-bottom: 16px; }

.result-info {
    background: #F7FAFC;
    border-radius: 8px;
    padding: 16px;
    margin-bottom: 20px;
    text-align: left;
}
.info-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 0;
    border-bottom: 1px solid #E2E8F0;
}
.info-row:last-child { border-bottom: none; }
.info-label { font-size: 13px; color: #A0AEC0; }
.info-value { font-weight: 500; color: #2D3748; }

.checkin-btn { width: 200px; border-radius: 8px; }

.scan-tips { margin-top: 16px; }
.scan-tips h4 { font-size: 14px; color: #2D3748; margin-bottom: 8px; }
.scan-tips p { font-size: 13px; color: #718096; line-height: 1.8; padding-left: 4px; }
</style>
