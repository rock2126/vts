INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-handoff-v1-',tenant_id,'-zh-CN')),tenant_id,'zh-CN','怎样转人工？','打开当前客服对话，选择“转人工”。坐席接单后可以看到之前的聊天记录。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-handoff-v1-',tenant_id,'-zh-TW')),tenant_id,'zh-TW','如何轉人工？','開啟目前的客服對話，選擇「轉人工」。專員接手後可以看到先前的對話。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-handoff-v1-',tenant_id,'-en-US')),tenant_id,'en-US','How do I speak to a person?','Select “Talk to a person” in this conversation. The support agent can see your earlier messages.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-handoff-v1-',tenant_id,'-vi-VN')),tenant_id,'vi-VN','Làm sao để gặp nhân viên?','Chọn mục gặp nhân viên trong cuộc trò chuyện. Nhân viên sẽ thấy các tin nhắn trước đó.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-handoff-v1-',tenant_id,'-ja-JP')),tenant_id,'ja-JP','担当者と話すには？','チャットで担当者への引き継ぎを選んでください。担当者はこれまでの会話を確認できます。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-handoff-v1-',tenant_id,'-ms-MY')),tenant_id,'ms-MY','Bagaimana saya menghubungi pegawai?','Pilih untuk bercakap dengan pegawai dalam perbualan ini. Pegawai boleh melihat mesej terdahulu.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-handoff-v1-',tenant_id,'-id-ID')),tenant_id,'id-ID','Bagaimana cara menghubungi petugas?','Pilih opsi untuk berbicara dengan petugas di percakapan ini. Petugas dapat melihat pesan sebelumnya.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-handoff-v1-',tenant_id,'-th-TH')),tenant_id,'th-TH','ติดต่อเจ้าหน้าที่ได้อย่างไร','เลือกติดต่อเจ้าหน้าที่ในการสนทนานี้ เจ้าหน้าที่สามารถดูข้อความก่อนหน้าได้'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-history-v1-',tenant_id,'-en-US')),tenant_id,'en-US','Where can I read earlier support messages?','Open Customer support and select Conversations. Choose a conversation to see its messages.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-reset-v1-',tenant_id,'-en-US')),tenant_id,'en-US','How do I reset my password?','Open the sign-in page and choose the password recovery option. Follow the verification steps. If you cannot verify your account, ask a support agent for help.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-history-v1-',tenant_id,'-zh-CN')),tenant_id,'zh-CN','在哪里查看以前的客服聊天记录？','打开在线客服，点击“会话记录”，选择一段对话即可查看消息。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-reset-v1-',tenant_id,'-zh-CN')),tenant_id,'zh-CN','忘记登录密码怎么办？','在登录页选择找回密码，按页面提示完成验证。如果无法验证身份，可以在客服窗口转人工。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-history-v1-',tenant_id,'-zh-TW')),tenant_id,'zh-TW','如何查看以前的客服對話？','開啟線上客服，選擇「對話記錄」，再開啟想查看的對話。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-reset-v1-',tenant_id,'-zh-TW')),tenant_id,'zh-TW','忘記登入密碼怎麼辦？','在登入頁選擇找回密碼，依頁面指示完成驗證。如無法驗證身分，可在客服視窗轉人工。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-history-v1-',tenant_id,'-vi-VN')),tenant_id,'vi-VN','Xem lại tin nhắn ở đâu?','Mở hỗ trợ trực tuyến, chọn Hội thoại và mở cuộc trò chuyện cần xem.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-reset-v1-',tenant_id,'-vi-VN')),tenant_id,'vi-VN','Tôi quên mật khẩu thì làm gì?','Chọn khôi phục mật khẩu trên trang đăng nhập và làm theo hướng dẫn xác minh. Nếu không thể xác minh, hãy gặp nhân viên.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-history-v1-',tenant_id,'-ja-JP')),tenant_id,'ja-JP','以前の会話はどこで確認できますか？','サポートを開き、会話履歴から確認したい会話を選んでください。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-reset-v1-',tenant_id,'-ja-JP')),tenant_id,'ja-JP','パスワードを忘れた場合は？','ログイン画面でパスワードの再設定を選び、本人確認を進めてください。確認が難しい場合は担当者にご相談ください。'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-history-v1-',tenant_id,'-id-ID')),tenant_id,'id-ID','Di mana riwayat percakapan?','Buka dukungan pelanggan lalu pilih Percakapan dan buka percakapan yang ingin dibaca.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-reset-v1-',tenant_id,'-id-ID')),tenant_id,'id-ID','Bagaimana mengatur ulang kata sandi?','Buka halaman masuk dan pilih pemulihan kata sandi. Ikuti petunjuk verifikasi atau hubungi petugas.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-history-v1-',tenant_id,'-ms-MY')),tenant_id,'ms-MY','Di mana sejarah perbualan saya?','Buka Khidmat pelanggan dan pilih Perbualan untuk melihat mesej terdahulu.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-reset-v1-',tenant_id,'-ms-MY')),tenant_id,'ms-MY','Bagaimana menetapkan semula kata laluan?','Pilih pemulihan kata laluan di halaman log masuk dan ikut arahan pengesahan. Hubungi pegawai jika pengesahan gagal.'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-history-v1-',tenant_id,'-th-TH')),tenant_id,'th-TH','ดูประวัติข้อความได้ที่ไหน','เปิดบริการลูกค้า เลือกการสนทนา แล้วเปิดรายการที่ต้องการอ่าน'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;

INSERT INTO im_faq(id,tenant,language,question,answer)
SELECT MD5(CONCAT('im-reset-v1-',tenant_id,'-th-TH')),tenant_id,'th-TH','ลืมรหัสผ่านต้องทำอย่างไร','เลือกกู้คืนรหัสผ่านในหน้าเข้าสู่ระบบและทำตามขั้นตอนยืนยันตัวตน หากยืนยันไม่ได้ให้ติดต่อเจ้าหน้าที่'
FROM blade_tenant WHERE is_deleted=0
ON DUPLICATE KEY UPDATE id=im_faq.id;
