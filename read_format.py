import zipfile
import re
from pathlib import Path

docx = Path("文件/4+附件3：《公路桥梁初始检查信息系统设计与实现》个人设计报告格式.docx")
with zipfile.ZipFile(docx) as z:
    xml = z.read("word/document.xml").decode('utf-8')

pattern = re.compile(r'<w:t[^>]*>([^<]*)</w:t>')
paras = re.split(r'</w:p>', xml)
for i, para in enumerate(paras):
    para_texts = pattern.findall(para)
    if para_texts:
        text = "".join(para_texts).strip()
        if text:
            print(f"{i+1:3d}. {text}")
