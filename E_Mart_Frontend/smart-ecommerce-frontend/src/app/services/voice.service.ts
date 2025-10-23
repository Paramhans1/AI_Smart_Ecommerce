import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class VoiceService {
  private recognition: any;
  private isRecording = new BehaviorSubject<boolean>(false);
  public isRecording$ = this.isRecording.asObservable();

  constructor() {
    if ('webkitSpeechRecognition' in window) {
      this.recognition = new (window as any).webkitSpeechRecognition();
      this.recognition.continuous = false;
      this.recognition.interimResults = false;
      this.recognition.lang = 'en-US';
    }
  }

  startRecording(): Promise<string> {
    return new Promise((resolve, reject) => {
      if (!this.recognition) {
        reject('Speech recognition not supported');
        return;
      }

      this.isRecording.next(true);
      
      this.recognition.onresult = (event: any) => {
        const text = event.results[0][0].transcript;
        this.isRecording.next(false);
        resolve(text);
      };

      this.recognition.onerror = (event: any) => {
        this.isRecording.next(false);
        reject(event.error);
      };

      this.recognition.onend = () => {
        this.isRecording.next(false);
      };

      this.recognition.start();
    });
  }

  stopRecording(): void {
    if (this.recognition) {
      this.recognition.stop();
      this.isRecording.next(false);
    }
  }
}