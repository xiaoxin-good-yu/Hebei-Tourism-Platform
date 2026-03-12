<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue';

const props = defineProps({
  // 'none', 'username', 'password'
  focusTarget: {
    type: String,
    default: 'none'
  },
  // 'idle', 'validating', 'success', 'error'
  status: {
    type: String,
    default: 'idle'
  }
});

const containerRef = ref(null);
const mouseX = ref(0);
const mouseY = ref(0);

// Update mouse position
const handleMouseMove = (event) => {
  // Always track mouse for body movement, even if focused (optional, but looks better if they still slightly react)
  // But for eyes, we might want them locked if focused.
  
  mouseX.value = event.clientX;
  mouseY.value = event.clientY;
};

// Calculate eye position based on target (mouse or input)
const getEyeStyle = (baseX, baseY, limit = 8) => {
  let targetX = mouseX.value;
  let targetY = mouseY.value;

  // If focused, look at the approximate position of the input fields
  if (props.focusTarget === 'username') {
    const rect = containerRef.value?.getBoundingClientRect();
    if (rect) {
      targetX = rect.right + 150;
      targetY = rect.top + 150;
    }
  } else if (props.focusTarget === 'password') {
    const rect = containerRef.value?.getBoundingClientRect();
    if (rect) {
      targetX = rect.right + 150;
      targetY = rect.top + 250;
    }
  }

  if (!containerRef.value) return { transform: 'translate(0, 0)' };

  const rect = containerRef.value.getBoundingClientRect();
  const eyeAbsoluteX = rect.left + baseX;
  const eyeAbsoluteY = rect.top + baseY;

  const dx = targetX - eyeAbsoluteX;
  const dy = targetY - eyeAbsoluteY;
  const angle = Math.atan2(dy, dx);
  const distance = Math.min(limit, Math.sqrt(dx * dx + dy * dy) / 15);

  const moveX = Math.cos(angle) * distance;
  const moveY = Math.sin(angle) * distance;

  return {
    transform: `translate(${moveX}px, ${moveY}px)`
  };
};

// Calculate body movement (lean/rotate) based on mouse
const getBodyStyle = (intensity = 1, reverse = false) => {
  if (!containerRef.value) return {};
  
  // If focused, bodies stiffen up or lean towards input
  if (props.focusTarget !== 'none') {
     return {
        transform: 'translate(10px, 0) rotate(5deg)',
        transition: 'transform 0.5s ease'
     };
  }

  const rect = containerRef.value.getBoundingClientRect();
  const centerX = rect.left + rect.width / 2;
  const centerY = rect.top + rect.height / 2;
  
  const relX = (mouseX.value - centerX) / (window.innerWidth / 2); // -1 to 1
  const relY = (mouseY.value - centerY) / (window.innerHeight / 2); // -1 to 1
  
  const moveX = relX * 15 * intensity * (reverse ? -1 : 1);
  const moveY = relY * 5 * intensity;
  const rotate = relX * 5 * intensity * (reverse ? -1 : 1);
  
  return {
    transform: `translate(${moveX}px, ${moveY}px) rotate(${rotate}deg)`,
    transition: 'transform 0.1s ease-out'
  };
};

onMounted(() => {
  window.addEventListener('mousemove', handleMouseMove);
});

onUnmounted(() => {
  window.removeEventListener('mousemove', handleMouseMove);
});

// Mouth expressions
const mouthPath = computed(() => {
  if (props.status === 'success') {
    return 'M 10,10 Q 20,28 30,10'; // Big happy smile
  } else if (props.status === 'error') {
    return 'M 10,22 Q 20,5 30,22'; // Sad frown
  } else if (props.focusTarget !== 'none') {
    return 'M 13,18 Q 20,18 27,18'; // Small O or line
  }
  return 'M 10,18 Q 20,23 30,18'; // Cute slight smile
});

</script>

<template>
  <div class="mascots-container" ref="containerRef">
    <!-- Sky Elements -->
    <div class="sky-container">
      <div class="sun"></div>
      <div class="cloud cloud-1"></div>
      <div class="cloud cloud-2"></div>
      <div class="cloud cloud-3"></div>
      
      <div class="hot-air-balloon">
        <div class="balloon-body"></div>
        <div class="balloon-basket"></div>
        <div class="balloon-rope left"></div>
        <div class="balloon-rope right"></div>
      </div>
      
      <div class="brand-text">
        <h1>河北旅游</h1>
        <p>探索燕赵大地的壮丽河山</p>
      </div>
    </div>
    
    <!-- Decorative background elements (Bottom) -->
    <div class="bg-decoration hill-1"></div>
    <div class="bg-decoration hill-2"></div>
    
    <!-- Character 1: Purple (The Tall One) -->
    <div class="character purple" :style="getBodyStyle(0.8)">
      <div class="shamate-hair">
        <div class="spike spike-1"></div>
        <div class="spike spike-2"></div>
        <div class="spike spike-3"></div>
        <div class="spike spike-4"></div>
        <div class="spike spike-5"></div>
        <div class="spike spike-6"></div>
      </div>
      <div class="face-container">
        <div class="eyes">
          <div class="eye">
            <div class="pupil" :style="getEyeStyle(50, 400)"></div>
            <div class="highlight"></div>
          </div>
          <div class="eye">
            <div class="pupil" :style="getEyeStyle(90, 400)"></div>
            <div class="highlight"></div>
          </div>
        </div>
        <div class="cheeks">
          <div class="cheek"></div>
          <div class="cheek"></div>
        </div>
        <div class="mouth">
          <svg viewBox="0 0 40 30" width="40" height="30">
            <path :d="mouthPath" fill="none" stroke="#333" stroke-width="3" stroke-linecap="round" />
          </svg>
        </div>
      </div>
    </div>

    <!-- Character 2: Orange (The Round One) -->
    <div class="character orange" :style="getBodyStyle(1.2)">
      <div class="face-container">
        <div class="eyes">
          <div class="eye large">
            <div class="pupil" :style="getEyeStyle(210, 460)"></div>
            <div class="highlight"></div>
          </div>
          <div class="eye large">
            <div class="pupil" :style="getEyeStyle(270, 460)"></div>
            <div class="highlight"></div>
          </div>
        </div>
        <div class="cheeks">
          <div class="cheek"></div>
          <div class="cheek"></div>
        </div>
        <div class="mouth">
           <svg viewBox="0 0 40 30" width="40" height="30">
            <path :d="mouthPath" fill="none" stroke="#333" stroke-width="3" stroke-linecap="round" />
          </svg>
        </div>
      </div>
    </div>

    <!-- Character 3: Yellow (The Long One) -->
    <div class="character yellow" :style="getBodyStyle(1.0, true)">
      <div class="face-container">
        <div class="eyes">
          <div class="eye">
            <div class="pupil" :style="getEyeStyle(355, 430)"></div>
            <div class="highlight"></div>
          </div>
          <div class="eye">
            <div class="pupil" :style="getEyeStyle(395, 430)"></div>
            <div class="highlight"></div>
          </div>
        </div>
        <div class="mouth">
           <svg viewBox="0 0 40 30" width="40" height="30">
            <path :d="mouthPath" fill="none" stroke="#333" stroke-width="3" stroke-linecap="round" />
          </svg>
        </div>
      </div>
    </div>

    <!-- Character 4: Dark (The Small One) -->
    <div class="character dark" :style="getBodyStyle(1.5)">
       <div class="ears">
         <div class="ear left"></div>
         <div class="ear right"></div>
       </div>
       <div class="face-container">
         <div class="eyes">
          <div class="eye small">
            <div class="pupil" :style="getEyeStyle(155, 495, 3)"></div>
          </div>
          <div class="eye small">
            <div class="pupil" :style="getEyeStyle(175, 495, 3)"></div>
          </div>
        </div>
        <div class="cheeks small-cheeks">
           <div class="cheek"></div>
           <div class="cheek"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.mascots-container {
  width: 100%;
  height: 100%;
  position: relative;
  background: linear-gradient(180deg, #87CEEB 0%, #E0F7FA 80%, #C8E6C9 100%);
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: flex-end;
}

/* Sky Elements */
.sky-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
}

.sun {
  position: absolute;
  top: 40px;
  right: 40px;
  width: 80px;
  height: 80px;
  background: #FFD700;
  border-radius: 50%;
  box-shadow: 0 0 40px rgba(255, 215, 0, 0.6);
  animation: pulse-sun 4s infinite ease-in-out;
}

.cloud {
  position: absolute;
  background: #fff;
  border-radius: 50px;
  opacity: 0.9;
  filter: blur(1px);
}

.cloud::before, .cloud::after {
  content: '';
  position: absolute;
  background: #fff;
  border-radius: 50%;
}

.cloud-1 {
  width: 120px;
  height: 40px;
  top: 80px;
  left: 20%;
  animation: float-cloud 20s linear infinite;
}
.cloud-1::before { width: 50px; height: 50px; top: -25px; left: 20px; }
.cloud-1::after { width: 40px; height: 40px; top: -15px; left: 60px; }

.cloud-2 {
  width: 100px;
  height: 35px;
  top: 150px;
  left: 60%;
  animation: float-cloud 25s linear infinite reverse;
}
.cloud-2::before { width: 40px; height: 40px; top: -20px; left: 15px; }
.cloud-2::after { width: 35px; height: 35px; top: -15px; left: 50px; }

.cloud-3 {
  width: 80px;
  height: 30px;
  top: 50px;
  left: 80%;
  opacity: 0.7;
  animation: float-cloud 30s linear infinite;
}

.hot-air-balloon {
  position: absolute;
  top: 100px;
  left: 10%;
  width: 60px;
  height: 80px;
  animation: float-balloon 6s ease-in-out infinite;
  z-index: 2;
}

.balloon-body {
  width: 60px;
  height: 70px;
  background: radial-gradient(circle at 30% 30%, #ff7675, #d63031);
  border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
  position: relative;
}

.balloon-basket {
  width: 20px;
  height: 15px;
  background: #b2bec3;
  border-radius: 4px;
  position: absolute;
  bottom: -25px;
  left: 20px;
}

.balloon-rope {
  width: 1px;
  height: 25px;
  background: #636e72;
  position: absolute;
  bottom: -25px;
}
.balloon-rope.left { left: 20px; transform: rotate(10deg); }
.balloon-rope.right { right: 20px; transform: rotate(-10deg); }


.brand-text {
  position: absolute;
  top: 40px;
  left: 40px;
  z-index: 5;
  /* Remove box style */
  background: none;
  backdrop-filter: none;
  padding: 0;
  border: none;
  box-shadow: none;
}

.brand-text h1 {
  font-size: 38px;
  font-weight: 900;
  margin: 0;
  color: #2c3e50;
  letter-spacing: 3px;
  /* Add white outline/glow to separate from background */
  text-shadow: 
    2px 2px 0 #fff,
    -1px -1px 0 #fff,  
    1px -1px 0 #fff,
    -1px 1px 0 #fff,
    1px 1px 0 #fff,
    0 5px 15px rgba(0,0,0,0.15);
}

.brand-text p {
  font-size: 16px;
  margin: 10px 0 0;
  color: #4a5568;
  font-weight: 700;
  letter-spacing: 2px;
  text-shadow: 1px 1px 0 #fff;
}

/* Hills */
.bg-decoration {
  position: absolute;
  bottom: 0;
  border-radius: 50% 50% 0 0;
}

.hill-1 {
  width: 120%;
  height: 120px;
  background: #81C784; /* Green hill */
  bottom: -20px;
  left: -10%;
  z-index: 2;
}

.hill-2 {
  width: 100%;
  height: 180px;
  background: #A5D6A7; /* Light green hill */
  bottom: -40px;
  right: -20%;
  z-index: 1;
}

@keyframes pulse-sun {
  0%, 100% { transform: scale(1); box-shadow: 0 0 40px rgba(255, 215, 0, 0.6); }
  50% { transform: scale(1.1); box-shadow: 0 0 60px rgba(255, 215, 0, 0.8); }
}

@keyframes float-cloud {
  0% { transform: translateX(0); }
  50% { transform: translateX(20px); }
  100% { transform: translateX(0); }
}

@keyframes float-balloon {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

/* Common Character Styles */
.character {
  position: absolute;
  bottom: -10px; /* Adjust for hills */
  display: flex;
  flex-direction: column;
  align-items: center;
  transform-origin: bottom center;
  box-shadow: 0 10px 20px rgba(0,0,0,0.2);
  z-index: 10;
}

.face-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  position: relative;
}

.eyes {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
  z-index: 2;
}

.eye {
  background: white;
  border-radius: 50%;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: inset 0 2px 5px rgba(0,0,0,0.1);
  overflow: hidden;
}

.pupil {
  background: #2d3436;
  border-radius: 50%;
  position: absolute;
}

.highlight {
  position: absolute;
  top: 20%;
  left: 20%;
  width: 30%;
  height: 30%;
  background: white;
  border-radius: 50%;
  opacity: 0.8;
  z-index: 5;
}

.cheeks {
  display: flex;
  justify-content: space-between;
  width: 70%;
  position: absolute;
  top: 45px;
}

.cheek {
  width: 12px;
  height: 8px;
  background-color: rgba(255, 100, 100, 0.2);
  border-radius: 50%;
  filter: blur(2px);
}

.mouth {
  margin-top: 5px;
  z-index: 2;
}

/* Character 1: Purple (Tall) */
.purple {
  width: 120px;
  height: 190px;
  background: linear-gradient(135deg, #a29bfe 0%, #6c5ce7 100%);
  border-radius: 50px 50px 20px 20px;
  left: 30px;
  padding-top: 60px;
  z-index: 10;
}

.shamate-hair {
  position: absolute;
  top: -50px;
  left: -20px;
  width: 160px;
  height: 100px;
  z-index: 15;
}

.spike {
  position: absolute;
  bottom: 0;
  background: #2d3436;
  transform-origin: bottom center;
}

.spike-1 {
  left: 10px;
  width: 40px;
  height: 90px;
  clip-path: polygon(0 100%, 50% 0, 100% 100%);
  transform: rotate(-30deg);
}

.spike-2 {
  left: 40px;
  width: 50px;
  height: 120px;
  clip-path: polygon(0 100%, 50% 0, 100% 100%);
  transform: rotate(-10deg);
  z-index: 2;
}

.spike-3 {
  left: 70px;
  width: 45px;
  height: 100px;
  clip-path: polygon(0 100%, 50% 0, 100% 100%);
  transform: rotate(15deg);
}

.spike-4 {
  left: 95px;
  width: 40px;
  height: 80px;
  clip-path: polygon(0 100%, 50% 0, 100% 100%);
  transform: rotate(35deg);
}

.spike-5 {
  left: 110px;
  width: 30px;
  height: 60px;
  clip-path: polygon(0 100%, 50% 0, 100% 100%);
  transform: rotate(60deg);
}

.spike-6 {
  /* Sideburns */
  bottom: -30px;
  left: 0;
  width: 25px;
  height: 60px;
  clip-path: polygon(0 0, 100% 0, 50% 100%);
  transform: rotate(10deg);
}

.purple .eye {
  width: 28px;
  height: 28px;
}
.purple .pupil {
  width: 12px;
  height: 12px;
}

/* Character 2: Orange (Round) */
.orange {
  width: 150px;
  height: 130px;
  background: linear-gradient(135deg, #fab1a0 0%, #e17055 100%);
  border-radius: 50% 50% 15px 15px;
  left: 150px; /* Overlap slightly */
  bottom: -10px;
  z-index: 12; /* In front */
  padding-top: 35px;
}

.orange .eye.large {
  width: 32px;
  height: 32px;
}
.orange .pupil {
  width: 14px;
  height: 14px;
}
.orange .cheeks {
  width: 80%;
  top: 55px;
}

/* Character 3: Yellow (Long/Pill) */
.yellow {
  width: 80px;
  height: 160px;
  background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 100%);
  border-radius: 40px;
  right: 60px;
  bottom: -30px;
  padding-top: 40px;
}

.yellow .eye {
  width: 26px;
  height: 26px;
}
.yellow .pupil {
  width: 10px;
  height: 10px;
}
.yellow .mouth {
  margin-top: 15px;
}

/* Character 4: Dark (Small Blob) */
.dark {
  width: 70px;
  height: 80px;
  background: linear-gradient(135deg, #636e72 0%, #2d3436 100%);
  border-radius: 35px 35px 10px 10px;
  left: 120px;
  bottom: 0;
  z-index: 13;
  padding-top: 25px;
}

.dark .ears {
  position: absolute;
  top: -10px;
  width: 100%;
  display: flex;
  justify-content: space-between;
  padding: 0 5px;
}

.dark .ear {
  width: 15px;
  height: 15px;
  background: #2d3436;
  border-radius: 50%;
}

.dark .eye.small {
  width: 14px;
  height: 14px;
}
.dark .pupil {
  width: 6px;
  height: 6px;
}

.small-cheeks {
  top: 32px;
  width: 80%;
}
.small-cheeks .cheek {
  width: 8px;
  height: 6px;
  background-color: rgba(255, 100, 100, 0.4);
}
</style>
