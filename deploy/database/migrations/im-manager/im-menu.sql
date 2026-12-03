INSERT INTO blade_menu (id,parent_id,code,name,alias,path,sort,category,is_open,is_deleted)
SELECT 202612020060120001,parent.id,'msg:im-desk','客服工作台','im-desk','/msg/im-desk',5,1,1,0
FROM blade_menu AS parent WHERE parent.code='msg' AND parent.is_deleted=0
ON DUPLICATE KEY UPDATE id=202612020060120001;
INSERT INTO blade_role_menu (id,role_id,menu_id)
SELECT 202612020060120002,r.id,m.id FROM blade_role r JOIN blade_menu m ON m.code='msg:im-desk'
WHERE r.id=1123598816738675201 AND r.role_alias='administrator' AND r.is_deleted=0 AND m.is_deleted=0
ON DUPLICATE KEY UPDATE id=202612020060120002;
