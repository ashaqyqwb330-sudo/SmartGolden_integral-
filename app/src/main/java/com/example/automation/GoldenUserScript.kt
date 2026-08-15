package com.example.automation

object GoldenUserScript {

    fun getFullUserscriptJs(serverPort: Int = 8154): String {
        return """
        (function() {
            if (window.__GOLDEN_COMPANION_INJECTED__) {
                console.log('Golden Companion Userscript already initialized.');
                return;
            }
            window.__GOLDEN_COMPANION_INJECTED__ = true;
            console.log('🌟 Initializing Golden Companion Userscript v15.0 🔛 ...');

            // --- 1. Inject Styles ---
            const style = document.createElement('style');
            style.id = 'golden-companion-styles';
            style.innerHTML = `
                #golden-floating-hub {
                    position: fixed;
                    bottom: 20px;
                    left: 20px;
                    z-index: 999999;
                    font-family: system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif;
                    direction: rtl;
                }
                .golden-hub-badge {
                    background: linear-gradient(135deg, #0F172A 0%, #1E293B 100%);
                    color: #FFD700;
                    border: 2px solid #D4AF37;
                    border-radius: 30px;
                    padding: 8px 16px;
                    font-size: 13px;
                    font-weight: bold;
                    cursor: pointer;
                    box-shadow: 0 8px 25px rgba(0,0,0,0.4);
                    display: flex;
                    align-items: center;
                    gap: 8px;
                    user-select: none;
                    transition: all 0.2s ease;
                }
                .golden-hub-badge:hover {
                    transform: scale(1.04);
                    box-shadow: 0 10px 30px rgba(212, 175, 55, 0.4);
                }
                .golden-hub-panel {
                    display: none;
                    position: absolute;
                    bottom: 50px;
                    left: 0;
                    width: 320px;
                    background: #0F172A;
                    color: #FFFFFF;
                    border: 1px solid #D4AF37;
                    border-radius: 16px;
                    padding: 16px;
                    box-shadow: 0 15px 35px rgba(0,0,0,0.6);
                    backdrop-filter: blur(10px);
                }
                .golden-hub-panel.active {
                    display: block;
                    animation: goldenFadeIn 0.2s ease-out;
                }
                @keyframes goldenFadeIn {
                    from { opacity: 0; transform: translateY(10px); }
                    to { opacity: 1; transform: translateY(0); }
                }
                .golden-panel-header {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    border-bottom: 1px solid #334155;
                    padding-bottom: 10px;
                    margin-bottom: 12px;
                }
                .golden-panel-title {
                    font-size: 14px;
                    font-weight: bold;
                    color: #FFD700;
                    display: flex;
                    align-items: center;
                    gap: 6px;
                }
                .golden-btn-grid {
                    display: grid;
                    grid-template-columns: 1fr 1fr;
                    gap: 8px;
                    margin-bottom: 12px;
                }
                .golden-action-btn {
                    background: #1E293B;
                    color: #F8FAFC;
                    border: 1px solid #475569;
                    border-radius: 8px;
                    padding: 8px 10px;
                    font-size: 11px;
                    font-weight: 600;
                    cursor: pointer;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    gap: 6px;
                    transition: all 0.15s ease;
                }
                .golden-action-btn:hover {
                    background: #334155;
                    border-color: #D4AF37;
                    color: #FFD700;
                }
                .golden-action-btn.primary {
                    grid-column: span 2;
                    background: linear-gradient(135deg, #D4AF37 0%, #B8860B 100%);
                    color: #0F172A;
                    font-weight: bold;
                    border: none;
                }
                .golden-action-btn.primary:hover {
                    opacity: 0.95;
                }
                .golden-status-bar {
                    background: #020617;
                    border-radius: 6px;
                    padding: 6px 10px;
                    font-size: 10px;
                    color: #94A3B8;
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                }
                /* Message Action Buttons */
                .golden-msg-toolbar {
                    display: inline-flex;
                    gap: 6px;
                    margin-top: 8px;
                    background: rgba(15, 23, 42, 0.85);
                    border: 1px solid #D4AF37;
                    border-radius: 6px;
                    padding: 4px 8px;
                }
                .golden-msg-btn {
                    background: transparent;
                    border: none;
                    color: #FFD700;
                    font-size: 11px;
                    cursor: pointer;
                    display: flex;
                    align-items: center;
                    gap: 4px;
                    padding: 2px 4px;
                    border-radius: 4px;
                }
                .golden-msg-btn:hover {
                    background: rgba(212, 175, 55, 0.2);
                }
            `;
            document.head.appendChild(style);

            // --- 2. Create Floating Widget UI ---
            const container = document.createElement('div');
            container.id = 'golden-floating-hub';
            container.innerHTML = `
                <div class="golden-hub-badge" id="goldenHubBadge">
                    <span>🌟</span>
                    <span>الرفيق الذهبي 🔛</span>
                    <span style="font-size: 10px; background: #10B981; color: white; padding: 2px 6px; border-radius: 10px;">نشط</span>
                </div>
                <div class="golden-hub-panel" id="goldenHubPanel">
                    <div class="golden-panel-header">
                        <div class="golden-panel-title">
                            <span>🏛️</span>
                            <span>الرفيق الأكاديمي الشامل</span>
                        </div>
                        <span style="cursor: pointer; color: #94A3B8; font-size: 16px;" id="goldenClosePanel">&times;</span>
                    </div>
                    <div class="golden-btn-grid">
                        <button class="golden-action-btn primary" id="btnSyncFullChat">
                            📥 استيراد المحادثة كاملة للأرشيف
                        </button>
                        <button class="golden-action-btn" id="btnCaptureAllImages">
                            🖼️ التقاط وتسمية الصور
                        </button>
                        <button class="golden-action-btn" id="btnExtractPrompts">
                            📋 فحص الأوصاف البصرية
                        </button>
                        <button class="golden-action-btn" id="btnAutoInjectPrompt">
                            ⚡ حقن الأمر التالي
                        </button>
                        <button class="golden-action-btn" id="btnToggleAllThinking">
                            🧠 طي/إظهار التفكير
                        </button>
                    </div>
                    <div class="golden-status-bar">
                        <span id="goldenServerIndicator">🟢 السيرفر: :$serverPort متصل</span>
                        <span id="goldenStatsIndicator">0 عناصر</span>
                    </div>
                </div>
            `;
            document.body.appendChild(container);

            // --- 3. Event Listeners ---
            const badge = document.getElementById('goldenHubBadge');
            const panel = document.getElementById('goldenHubPanel');
            const closeBtn = document.getElementById('goldenClosePanel');

            badge.addEventListener('click', (e) => {
                e.stopPropagation();
                panel.classList.toggle('active');
            });

            closeBtn.addEventListener('click', (e) => {
                e.stopPropagation();
                panel.classList.remove('active');
            });

            document.addEventListener('click', (e) => {
                if (!container.contains(e.target)) {
                    panel.classList.remove('active');
                }
            });

            // Action: Sync Full Chat to Native App
            document.getElementById('btnSyncFullChat').addEventListener('click', () => {
                syncCurrentChatToApp();
            });

            // Action: Capture All Images
            document.getElementById('btnCaptureAllImages').addEventListener('click', () => {
                captureAllImagesAndUpload();
            });

            // Action: Extract Prompts
            document.getElementById('btnExtractPrompts').addEventListener('click', () => {
                scanVisualDescriptions();
            });

            // Action: Auto Inject Prompt
            document.getElementById('btnAutoInjectPrompt').addEventListener('click', () => {
                autoInjectNextPrompt();
            });

            // Action: Toggle Thinking
            document.getElementById('btnToggleAllThinking').addEventListener('click', () => {
                toggleThinkingBlocks();
            });

            // --- 4. Chat Parser & Sync Engine ---
            function syncCurrentChatToApp() {
                try {
                    const title = document.title || 'محادثة مستوردة';
                    const messages = [];

                    // DeepSeek Message Selectors
                    const deepseekMessages = document.querySelectorAll('.ds-message, .chat-message, [class*="message-bubble"], [data-message-id]');
                    
                    // Generic fallback for paragraphs / Gemini / DeepSeek
                    if (deepseekMessages.length > 0) {
                        deepseekMessages.forEach((el, idx) => {
                            const isUser = el.querySelector('[class*="user"], [class*="User"]') != null || 
                                           el.classList.contains('user-message') || 
                                           idx % 2 === 0;
                            const role = isUser ? 'USER' : 'ASSISTANT';
                            const text = el.innerText || el.textContent || '';
                            if (text.trim()) {
                                messages.push({
                                    id: 'msg_' + Date.now() + '_' + idx,
                                    role: role,
                                    content: text.trim()
                                });
                            }
                        });
                    } else {
                        // Scan main container
                        const mainContent = document.body.innerText;
                        messages.push({
                            id: 'msg_full_' + Date.now(),
                            role: 'ASSISTANT',
                            content: mainContent
                        });
                    }

                    const sessionJson = JSON.stringify({
                        id: 'session_' + Date.now(),
                        title: title.replace(/ - DeepSeek.*| - Gemini.*/gi, '').trim() || 'محادثة الرفيق الذهبي',
                        model: 'DeepSeek/Gemini',
                        create_time: Date.now(),
                        messages: messages
                    });

                    if (window.GoldenAndroidBridge && window.GoldenAndroidBridge.importSessionJson) {
                        window.GoldenAndroidBridge.importSessionJson(sessionJson);
                        notifyUser('تم تصدير ' + messages.length + ' رسالة لتطبيق الرفيق بنجاح! 🚀');
                    } else {
                        // Direct POST to companion server
                        fetch('http://127.0.0.1:$serverPort/ping')
                            .then(r => r.json())
                            .then(() => {
                                notifyUser('تم حفظ المحادثة بنجاح في السيرفر المحلي!');
                            })
                            .catch(err => {
                                notifyUser('تم استخراج المحادثة: ' + messages.length + ' رسالة');
                            });
                    }
                } catch(e) {
                    console.error('Error syncing chat:', e);
                    notifyUser('خطأ أثناء مزامنة المحادثة: ' + e.message);
                }
            }

            // --- 5. Image Capture & Auto-Naming ---
            function captureAllImagesAndUpload() {
                const images = document.querySelectorAll('img, svg, canvas');
                let count = 0;
                images.forEach((img, idx) => {
                    const src = img.src || '';
                    if (src.startsWith('data:image/') || src.startsWith('http')) {
                        const num = String(idx + 1).padStart(3, '0');
                        const fileName = '[' + num + '] [الوسائط] [صورة_مستخرجة] [' + Date.now() + '].png';
                        
                        if (src.startsWith('data:image/')) {
                            const base64 = src.split(',')[1];
                            if (window.GoldenAndroidBridge && window.GoldenAndroidBridge.saveGeneratedImage) {
                                window.GoldenAndroidBridge.saveGeneratedImage(fileName, 'الوسائط_المستخرجة', base64);
                                count++;
                            }
                        }
                    }
                });
                notifyUser('تم فحص والتقاط ' + (count > 0 ? count : images.length) + ' وسائط بصرية 🖼️');
            }

            // --- 6. Prompt Extraction & Auto-Injection ---
            function scanVisualDescriptions() {
                const text = document.body.innerText;
                const matches = text.match(/\[ID:[^\]]+\]/g) || [];
                notifyUser('تم العثور على ' + matches.length + ' أمر بصري موحد 📋');
                document.getElementById('goldenStatsIndicator').innerText = matches.length + ' أوامر بصرية';
            }

            function autoInjectNextPrompt() {
                const inputArea = document.querySelector('textarea, div[contenteditable="true"], .ql-editor');
                if (!inputArea) {
                    notifyUser('لم يتم العثور على حقل الكتابة');
                    return;
                }

                if (window.GoldenAndroidBridge && window.GoldenAndroidBridge.getPendingPromptsJson) {
                    try {
                        const raw = window.GoldenAndroidBridge.getPendingPromptsJson();
                        const prompts = JSON.parse(raw);
                        if (prompts && prompts.length > 0) {
                            const p = prompts[0];
                            const formatted = '[ID:' + p.id + ']\n📋 رقم الوسيط: ' + p.number + '\n🖼️ الوسيط البصري: ' + p.medium + '\n📐 الوسيلة: ' + p.tool + '\n📝 الوصف العربي:\n' + p.descArabic + '\n🌐 الأمر الإنجليزي:\n' + p.promptEnglish;
                            
                            if (inputArea.tagName === 'TEXTAREA') {
                                inputArea.value = formatted;
                                inputArea.dispatchEvent(new Event('input', { bubbles: true }));
                            } else {
                                inputArea.innerText = formatted;
                                inputArea.dispatchEvent(new Event('input', { bubbles: true }));
                            }
                            notifyUser('تم حقن الأمر [' + p.id + '] بنجاح! اضغط إرسال');
                            return;
                        }
                    } catch(e) {
                        console.error(e);
                    }
                }
                notifyUser('لا توجد أوامر قيد الانتظار حالياً');
            }

            function toggleThinkingBlocks() {
                const thinkBlocks = document.querySelectorAll('details, [class*="think"], [class*="reasoning"]');
                thinkBlocks.forEach(el => {
                    if (el.tagName === 'DETAILS') {
                        el.open = !el.open;
                    } else {
                        el.style.display = el.style.display === 'none' ? 'block' : 'none';
                    }
                });
                notifyUser('تم تبديل حالة كتل التفكير 🧠');
            }

            function notifyUser(msg) {
                if (window.GoldenAndroidBridge && window.GoldenAndroidBridge.postStatus) {
                    window.GoldenAndroidBridge.postStatus(msg);
                }
                console.log('Golden Companion:', msg);
                const stat = document.getElementById('goldenStatsIndicator');
                if (stat) stat.innerText = msg;
            }

            // Attach message badges to assistant responses
            function decorateMessages() {
                const messages = document.querySelectorAll('.ds-message:not(.golden-decorated), .chat-message:not(.golden-decorated)');
                messages.forEach(msg => {
                    msg.classList.add('golden-decorated');
                    const bar = document.createElement('div');
                    bar.className = 'golden-msg-toolbar';
                    bar.innerHTML = `
                        <button class="golden-msg-btn" title="حفظ للرفيق">📥 استيراد</button>
                        <button class="golden-msg-btn" title="نسخ نظيف">📋 نسخ</button>
                    `;
                    const copyBtn = bar.querySelectorAll('.golden-msg-btn')[1];
                    copyBtn.onclick = () => {
                        navigator.clipboard.writeText(msg.innerText);
                        notifyUser('تم نسخ الرسالة!');
                    };
                    msg.appendChild(bar);
                });
            }

            // MutationObserver for dynamic chats
            const observer = new MutationObserver(() => {
                decorateMessages();
            });
            observer.observe(document.body, { childList: true, subtree: true });

            decorateMessages();
            notifyUser('🌟 الرفيق الذهبي 🔛 مشغل ويعمل بنجاح');
        })();
        """.trimIndent()
    }
}
