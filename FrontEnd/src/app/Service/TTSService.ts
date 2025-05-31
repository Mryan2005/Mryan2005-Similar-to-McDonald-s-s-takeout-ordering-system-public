import { Injectable } from "@angular/core";

@Injectable({
    providedIn: 'root'
})

export class TTSService {
    public speakText(text: string) {
        const utterance = new SpeechSynthesisUtterance(text);
        utterance.lang = "zh-CN"; // 设置语言为中文
        utterance.rate = 1; // 设置语速
        utterance.pitch = 1; // 设置音调
        window.speechSynthesis.speak(utterance); // 开始朗读
    }
}
