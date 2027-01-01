// Connects the player buttons to the video
const player = document.querySelector('.player');
const video = player.querySelector('video');
const seek = player.querySelector('.player-seek');
const time = player.querySelector('.player-time');

function onClick(name, action) {
    player.querySelector('.player-' + name).addEventListener('click', action);
}

function togglePlay() {
    if (video.paused) {
        video.play().catch(() => time.textContent = 'Video is not available');
    } else {
        video.pause();
    }
}

video.addEventListener('click', togglePlay);
onClick('play', togglePlay);
onClick('mute', () => {
    video.muted = !video.muted;
    player.classList.toggle('muted', video.muted);
});
onClick('speed', () => {
    video.playbackRate = video.playbackRate === 2 ? 1 : video.playbackRate + 0.5;
    time.textContent = video.playbackRate + 'x';
});
onClick('cc', () => player.classList.toggle('no-caption'));
onClick('expand', () => document.fullscreenElement ? document.exitFullscreen() : player.requestFullscreen());

video.addEventListener('play', () => player.classList.add('playing'));
video.addEventListener('pause', () => player.classList.remove('playing'));
video.addEventListener('timeupdate', () => {
    const seconds = Math.floor(video.currentTime);
    time.textContent = Math.floor(seconds / 60) + ':' + String(seconds % 60).padStart(2, '0');
    seek.value = video.currentTime / video.duration * 100 || 0;
    seek.style.setProperty('--played', seek.value + '%');
});
seek.addEventListener('input', () => {
    if (video.duration) {
        video.currentTime = seek.value / 100 * video.duration;
    }
});
