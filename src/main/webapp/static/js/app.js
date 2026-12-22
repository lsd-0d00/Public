/* 青藤社团云 前端交互脚本：二次确认、防重复提交与签到码倒计时提示 */
(function () {
    'use strict';

    document.addEventListener('DOMContentLoaded', function () {
        // 1) 带 data-confirm 的按钮/链接：点击时二次确认
        document.querySelectorAll('button[data-confirm], a[data-confirm]').forEach(function (el) {
            el.addEventListener('click', function (e) {
                if (!window.confirm(el.getAttribute('data-confirm'))) {
                    e.preventDefault();
                    e.stopImmediatePropagation();
                }
            });
        });

        // 2) 表单：data-confirm 提交前确认；data-once 提交后禁用按钮，防止重复提交（PRG 模式配合）
        document.querySelectorAll('form').forEach(function (form) {
            form.addEventListener('submit', function (e) {
                if (form.dataset.confirm && !window.confirm(form.dataset.confirm)) {
                    e.preventDefault();
                    return;
                }
                if (form.dataset.once) {
                    if (form.dataset.submitted === '1') {
                        e.preventDefault();
                        return;
                    }
                    form.dataset.submitted = '1';
                    var submitter = e.submitter;
                    var buttons = Array.prototype.slice.call(form.querySelectorAll('button[type=submit]'));
                    window.setTimeout(function () {
                        buttons.forEach(function (b) {
                            b.disabled = true;
                            b.classList.add('is-loading');
                        });
                    }, 0);
                    if (submitter && submitter.name) {
                        // 提交按钮 name=value（如 decision=APPROVE/REJECT）需随表单一起提交，浏览器默认已处理
                        submitter.classList.add('is-loading');
                    }
                }
            });
        });

        // 3) 签到码 / 会话有效期倒计时（以服务端时间为基准，仅作页面提示）
        document.querySelectorAll('.countdown').forEach(function (box) {
            var expire = Number(box.dataset.expire);
            var serverNow = Number(box.dataset.serverNow || Date.now());
            if (!isFinite(expire) || expire <= 0) {
                return;
            }
            var skew = Date.now() - serverNow;
            var valueEl = box.querySelector('.countdown-value');
            var timer = null;

            function tick() {
                var remain = Math.round((expire - (Date.now() - skew)) / 1000);
                if (remain <= 0) {
                    if (valueEl) {
                        valueEl.textContent = '已过期';
                    }
                    box.classList.add('expired');
                    if (timer) {
                        window.clearInterval(timer);
                        timer = null;
                    }
                    return;
                }
                if (valueEl) {
                    valueEl.textContent = String(remain);
                }
            }

            tick();
            timer = window.setInterval(tick, 1000);
        });

        // 4) 确认密码输入框：若存在 id 为 regPassword / regConfirm 的注册表单，实时提示不一致
        var pwd = document.getElementById('regPassword');
        var confirm = document.getElementById('regConfirm');
        if (pwd && confirm) {
            var checkMatch = function () {
                if (confirm.value && pwd.value !== confirm.value) {
                    confirm.setCustomValidity('两次输入的密码不一致');
                } else {
                    confirm.setCustomValidity('');
                }
            };
            pwd.addEventListener('input', checkMatch);
            confirm.addEventListener('input', checkMatch);
        }
    });
})();
