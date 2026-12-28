ObjC.import('Cocoa');
ObjC.import('Foundation');
ObjC.import('stdlib');

var BASE_RULE = {
    eyebrow: 'GÖZ EGZERSİZİ ZAMANI (5 SN HAZIRLIK + 20 SN ODAK)',
    title: '20-20-20 Kuralı',
    body: '20-20-20 Kuralı: Bilgisayar veya telefon başında çalışırken 20 dakikada bir gözlerinizi ekrandan ayırıp yaklaşık 6 metre (20 feet) ilerideki bir noktaya 20 saniye odaklanın.'
};

var BONUS_EXERCISES = [
    {
        eyebrow: 'EK EGZERSİZ • GÖZ KURULUĞU ÖNLEME',
        title: 'Bilinçli Göz Kırpma',
        body: 'Ekran karşısında göz kırpma sayısı azalır. Gözlerinizi nazikçe tam kapatıp birkaç saniye bekleyin ve ardından açın. Yaklaşık her 10 saniyede bir kırpmaya çalışın.'
    },
    {
        eyebrow: 'EK EGZERSİZ • ODAK ESNEKLİĞİ',
        title: 'Yakın ve Uzak Odaklanma',
        body: 'Yakınınızdaki bir nesneye (örneğin kalem ucu veya parmağınız) birkaç saniye odaklanın. Ardından daha uzaktaki bir nesneye geçin.'
    },
    {
        eyebrow: 'EK EGZERSİZ • GÖZ KASLARI ESNETME',
        title: 'Dört Yönlü Göz Hareketi',
        body: 'Başınızı sabit tutarak gözlerinizi yukarı, aşağı, sağa ve sola yavaşça çevirin. Her yönde birkaç saniye durup setler arasında gözlerinizi kapatın.'
    }
];

function pickBonusExercise() {
    var statePath = '/tmp/goz_egzersizi_last_bonus';
    var lastIdx = -1;
    var existing = $.NSString.stringWithContentsOfFileEncodingError(
        statePath,
        $.NSUTF8StringEncoding,
        null
    );
    if (existing && !existing.isNil()) {
        var parsed = parseInt(ObjC.unwrap(existing).trim(), 10);
        if (!isNaN(parsed)) {
            lastIdx = parsed;
        }
    }

    var candidates = [];
    for (var i = 0; i < BONUS_EXERCISES.length; i++) {
        if (i !== lastIdx) {
            candidates.push(i);
        }
    }
    var chosenIdx = candidates[Math.floor(Math.random() * candidates.length)];
    var str = $.NSString.stringWithString(String(chosenIdx));
    str.writeToFileAtomicallyEncodingError(statePath, true, $.NSUTF8StringEncoding, null);
    return BONUS_EXERCISES[chosenIdx];
}

function run(argv) {
    // 1. Asama HER ZAMAN tam 25 saniye (5 sn hazirlik + 20 sn uzak odak)
    var baseSeconds = 25;
    if (argv && argv.length > 0 && parseInt(argv[0], 10) > 0) {
        baseSeconds = parseInt(argv[0], 10);
    }

    var bonusMode = 'random'; // 'random' | 'always' | 'never'
    if (argv && argv.length > 1 && argv[1]) {
        bonusMode = String(argv[1]);
    }

    var hasBonus = false;
    if (bonusMode === 'always') {
        hasBonus = true;
    } else if (bonusMode === 'never') {
        hasBonus = false;
    } else {
        hasBonus = (Math.random() < 0.5);
    }

    var stage1Seconds = baseSeconds;
    var stage2Seconds = hasBonus ? 20 : 0;
    if (argv && argv.length > 2 && parseInt(argv[2], 10) > 0) {
        stage2Seconds = parseInt(argv[2], 10);
    }

    var bonusExercise = hasBonus ? pickBonusExercise() : null;
    var currentStage = 1;
    var stageTotal = stage1Seconds;
    var remaining = stage1Seconds;

    var app = $.NSApplication.sharedApplication;
    app.setActivationPolicy($.NSApplicationActivationPolicyAccessory);

    // Baslangic bildirim sesi ve macOS bildirimi
    playSound('/System/Library/Sounds/Glass.aiff', '0.70');
    sendNotification(
        'Göz Egzersizi Zamanı (25 sn)',
        '5 sn hazırlık + 20 sn 6 metre uzağa odaklanma başladı.'
    );

    ObjC.registerSubclass({
        name: 'EyeTimerController',
        methods: {
            'skipClicked:': {
                types: ['void', ['id']],
                implementation: function (sender) {
                    $.exit(0);
                }
            },
            'snoozeClicked:': {
                types: ['void', ['id']],
                implementation: function (sender) {
                    $.exit(42);
                }
            },
            'tick:': {
                types: ['void', ['id']],
                implementation: function (timer) {
                    remaining -= 1;

                    if (remaining > 0) {
                        countdownLabel.stringValue = String(remaining);
                        progressBar.doubleValue = stageTotal - remaining;
                        return;
                    }

                    // 1. Asama (25 sn) tamamlandi: Yeni egzersiz gelse de gelmese de belirgin bildirim ve ses cal!
                    if (currentStage === 1 && remaining === 0) {
                        playSound('/System/Library/Sounds/Ping.aiff', '0.80');

                        if (hasBonus && bonusExercise) {
                            sendNotification(
                                '20-20-20 Tamamlandı • Ek Egzersiz: ' + bonusExercise.title,
                                'Şimdi ' + stage2Seconds + ' saniyelik kısa ek egzersiz başladı.'
                            );

                            currentStage = 2;
                            stageTotal = stage2Seconds;
                            remaining = stage2Seconds;

                            eyebrowLabel.stringValue = bonusExercise.eyebrow;
                            eyebrowLabel.setTextColor(
                                $.NSColor.colorWithCalibratedRedGreenBlueAlpha(0.55, 0.82, 0.98, 1.0)
                            );
                            titleLabel.stringValue = bonusExercise.title;
                            countdownLabel.stringValue = String(remaining);
                            countdownLabel.setTextColor(
                                $.NSColor.colorWithCalibratedRedGreenBlueAlpha(0.55, 0.82, 0.98, 1.0)
                            );
                            ruleLabel.stringValue = bonusExercise.body;
                            hintLabel.stringValue = 'Ek egzersiz aktif. İsterseniz Atla düğmesiyle hemen kapatabilirsiniz.';
                            progressBar.setMaxValue(stageTotal);
                            progressBar.setDoubleValue(0);
                            return;
                        } else {
                            sendNotification(
                                'Göz Egzersizi Tamamlandı',
                                'Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz.'
                            );
                            countdownLabel.stringValue = '✓';
                            hintLabel.stringValue = 'Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz.';
                            progressBar.doubleValue = stageTotal;
                            return;
                        }
                    }

                    // 2. Asama (ek egzersiz) tamamlandiginda da bitis sesi ve bildirimi gonder
                    if (currentStage === 2 && remaining === 0) {
                        playSound('/System/Library/Sounds/Glass.aiff', '0.75');
                        sendNotification(
                            'Ek Egzersiz Tamamlandı',
                            'Gözleriniz dinlendi, çalışmaya dönebilirsiniz.'
                        );
                        countdownLabel.stringValue = '✓';
                        hintLabel.stringValue = 'Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz.';
                        progressBar.doubleValue = stageTotal;
                        return;
                    }

                    // remaining < 0 oldugunda (1 sn onay isareti gosterildikten sonra) kapat
                    timer.invalidate;
                    $.exit(0);
                }
            }
        }
    });

    var controller = $.EyeTimerController.alloc.init;

    var screenFrame = $.NSScreen.mainScreen.visibleFrame;
    var winWidth = 460;
    var winHeight = 296;
    var winX = screenFrame.origin.x + (screenFrame.size.width - winWidth) / 2;
    var winY = screenFrame.origin.y + (screenFrame.size.height - winHeight) * 0.62;
    var rect = $.NSMakeRect(winX, winY, winWidth, winHeight);

    var styleMask = $.NSWindowStyleMaskBorderless | $.NSWindowStyleMaskNonActivatingPanel;
    var panel = $.NSPanel.alloc.initWithContentRectStyleMaskBackingDefer(
        rect,
        styleMask,
        $.NSBackingStoreBuffered,
        false
    );

    panel.setFloatingPanel(true);
    panel.setLevel($.NSStatusWindowLevel);
    panel.setOpaque(false);
    panel.setBackgroundColor($.NSColor.clearColor);
    panel.setHasShadow(true);
    panel.setHidesOnDeactivate(false);
    panel.setMovableByWindowBackground(true);
    panel.setAppearance($.NSAppearance.appearanceNamed($.NSAppearanceNameDarkAqua));
    panel.setCollectionBehavior(
        $.NSWindowCollectionBehaviorCanJoinAllSpaces |
        $.NSWindowCollectionBehaviorFullScreenAuxiliary |
        $.NSWindowCollectionBehaviorStationary
    );

    var contentRect = $.NSMakeRect(0, 0, winWidth, winHeight);
    var cardView = $.NSBox.alloc.initWithFrame(contentRect);
    cardView.setBoxType($.NSBoxCustom);
    cardView.setTitlePosition($.NSNoTitle);
    cardView.setCornerRadius(18.0);
    cardView.setBorderWidth(1.0);
    cardView.setFillColor(
        $.NSColor.colorWithCalibratedRedGreenBlueAlpha(0.09, 0.11, 0.14, 0.96)
    );
    cardView.setBorderColor(
        $.NSColor.colorWithCalibratedRedGreenBlueAlpha(1.0, 1.0, 1.0, 0.18)
    );
    cardView.setContentViewMargins($.NSMakeSize(0, 0));

    var eyebrowLabel = makeLabel(
        $.NSMakeRect(20, 260, winWidth - 40, 18),
        BASE_RULE.eyebrow,
        $.NSFont.boldSystemFontOfSize(10.5),
        $.NSColor.colorWithCalibratedRedGreenBlueAlpha(0.96, 0.78, 0.42, 0.95)
    );
    cardView.addSubview(eyebrowLabel);

    var titleLabel = makeLabel(
        $.NSMakeRect(24, 232, winWidth - 48, 26),
        BASE_RULE.title,
        $.NSFont.boldSystemFontOfSize(19),
        $.NSColor.whiteColor
    );
    cardView.addSubview(titleLabel);

    var countdownLabel = makeLabel(
        $.NSMakeRect(24, 162, winWidth - 48, 66),
        String(remaining),
        $.NSFont.monospacedDigitSystemFontOfSizeWeight(56, $.NSFontWeightBold),
        $.NSColor.colorWithCalibratedRedGreenBlueAlpha(0.45, 0.88, 0.68, 1.0)
    );
    cardView.addSubview(countdownLabel);

    var ruleLabel = makeLabel(
        $.NSMakeRect(26, 92, winWidth - 52, 64),
        BASE_RULE.body,
        $.NSFont.systemFontOfSize(12.5),
        $.NSColor.colorWithWhiteAlpha(0.92, 1.0)
    );
    cardView.addSubview(ruleLabel);

    var initialHint = hasBonus
        ? '25 sn sonunda bildirim çalacak ve kısa ek egzersize geçilecek.'
        : '25 sn sonunda bitiş bildirimi ve sesi çalacak.';
    var hintLabel = makeLabel(
        $.NSMakeRect(26, 66, winWidth - 52, 20),
        initialHint,
        $.NSFont.systemFontOfSize(11.5),
        $.NSColor.colorWithCalibratedRedGreenBlueAlpha(0.62, 0.78, 0.95, 0.95)
    );
    cardView.addSubview(hintLabel);

    var progressBar = $.NSProgressIndicator.alloc.initWithFrame($.NSMakeRect(36, 48, winWidth - 72, 8));
    progressBar.setIndeterminate(false);
    progressBar.setMinValue(0);
    progressBar.setMaxValue(stageTotal);
    progressBar.setDoubleValue(0);
    cardView.addSubview(progressBar);

    var snoozeBtn = $.NSButton.alloc.initWithFrame($.NSMakeRect(108, 12, 116, 28));
    snoozeBtn.setTitle('5 dk Ertele');
    snoozeBtn.setBezelStyle($.NSBezelStyleRounded);
    snoozeBtn.setTarget(controller);
    snoozeBtn.setAction('snoozeClicked:');
    cardView.addSubview(snoozeBtn);

    var skipBtn = $.NSButton.alloc.initWithFrame($.NSMakeRect(236, 12, 116, 28));
    skipBtn.setTitle('Atla');
    skipBtn.setBezelStyle($.NSBezelStyleRounded);
    skipBtn.setTarget(controller);
    skipBtn.setAction('skipClicked:');
    cardView.addSubview(skipBtn);

    panel.setContentView(cardView);
    panel.orderFrontRegardless;

    var timer = $.NSTimer.timerWithTimeIntervalTargetSelectorUserInfoRepeats(
        1.0,
        controller,
        'tick:',
        null,
        true
    );
    $.NSRunLoop.currentRunLoop.addTimerForMode(timer, $.NSRunLoopCommonModes);

    app.run;
}

function makeLabel(frame, text, font, color) {
    var lbl = $.NSTextField.alloc.initWithFrame(frame);
    lbl.setStringValue(text);
    lbl.setBezeled(false);
    lbl.setDrawsBackground(false);
    lbl.setEditable(false);
    lbl.setSelectable(false);
    lbl.setUsesSingleLineMode(false);
    lbl.cell.setWraps(true);
    lbl.cell.setScrollable(false);
    lbl.setAlignment($.NSTextAlignmentCenter);
    lbl.setFont(font);
    lbl.setTextColor(color);
    return lbl;
}

function playSound(path, volume) {
    var task = $.NSTask.alloc.init;
    task.setLaunchPath('/usr/bin/afplay');
    task.setArguments(['-v', volume, path]);
    try {
        task.launch;
    } catch (e) {}
}

function sendNotification(title, body) {
    var task = $.NSTask.alloc.init;
    task.setLaunchPath('/usr/bin/osascript');
    var script = 'display notification "' + body.replace(/"/g, '\\"') + '" with title "' + title.replace(/"/g, '\\"') + '"';
    task.setArguments(['-e', script]);
    try {
        task.launch;
    } catch (e) {}
}
