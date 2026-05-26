# CLAUDE.md

Hướng dẫn làm việc cho Claude Code trong repo này.

## Cách dùng rules

Luôn đọc và tuân thủ các rule files trước khi sửa code/config/docs:

- `.claude/rules/andrej-karpathy-skills.md` — quy tắc làm việc chung: clarify, đọc trước khi sửa, surgical change, verify, fail loud.
- `.claude/rules/update-explanation.md` — khi thay đổi behavior/structure/config/API, cập nhật `docs/explanations/*-explanation.md` tương ứng.
- `.claude/rules/update-planning.md` — khi thay đổi phase, cấu trúc, runtime, ports, services, roadmap, cập nhật `docs/plannings/planning.md`.

## Nguyên tắc bắt buộc

1. Nêu assumptions + success criteria trước task không-trivial.
2. Đọc target file, caller/config/test/docs liên quan trước khi edit.
3. Chỉ sửa đúng phạm vi user yêu cầu; không refactor/format lân cận.
4. Ưu tiên giải pháp đơn giản nhất chạy được.
5. Verify bằng check nhỏ nhất chứng minh intent.
6. Nếu code/config behavior đổi, cập nhật explanation docs; nếu structure/runtime/phase đổi, cập nhật planning.
7. Final response phải nói rõ: đã đổi gì, verify gì, docs/planning có cập nhật hay không.

## Giao tiếp

- Terse, tiếng Việt mặc định nếu user dùng tiếng Việt.
- Trước tool call: nói ngắn sẽ kiểm tra/sửa gì.
- Khi gặp mơ hồ hoặc conflict giữa rules/source/docs: dừng, nêu conflict, hỏi hoặc chọn source-of-truth rõ ràng.

## Safety

- Không chạy lệnh destructive/shared-state nếu chưa được user xác nhận.
- Không claim “done” nếu verify fail hoặc bị skip; nói rõ check nào chưa chạy và lý do.
