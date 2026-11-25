#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
读取.doc文档内容并输出到文本文件
使用pywin32通过COM自动化读取.doc文件
"""

import sys
import os
import subprocess

# 安装pywin32
try:
    import win32com.client
except ImportError:
    print("正在安装pywin32...")
    subprocess.check_call([sys.executable, "-m", "pip", "install", "pywin32", "-q"])
    import win32com.client


def read_single_doc(file_path, output_path):
    """为每个文件创建独立的Word COM实例读取.doc文件"""
    if not os.path.exists(file_path):
        print(f"文件不存在: {file_path}")
        return
    
    print(f"正在读取: {file_path}")
    import pythoncom
    pythoncom.CoInitialize()
    word = None
    try:
        word = win32com.client.Dispatch("Word.Application")
        word.Visible = False
        word.DisplayAlerts = False
        
        doc = word.Documents.Open(os.path.abspath(file_path))
        
        content = []
        content.append(f"{'='*80}")
        content.append(f"文件: {os.path.basename(file_path)}")
        content.append(f"{'='*80}")
        content.append("")
        
        # 读取文档全部文本
        full_text = doc.Content.Text
        content.append(full_text)
        
        # 读取表格
        for i in range(1, doc.Tables.Count + 1):
            table = doc.Tables(i)
            content.append(f"\n--- 表格 {i} ---")
            for row_idx in range(1, table.Rows.Count + 1):
                row_data = []
                for col_idx in range(1, table.Columns.Count + 1):
                    try:
                        cell_text = table.Cell(row_idx, col_idx).Range.Text.strip()
                        cell_text = cell_text.replace('\r\x07', '').replace('\x07', '').strip()
                        row_data.append(cell_text)
                    except Exception:
                        row_data.append("")
                content.append(" | ".join(row_data))
            content.append("--- 表格结束 ---\n")
        
        doc.Close(False)
        
        text = "\n".join(content)
        
        with open(output_path, 'w', encoding='utf-8') as f:
            f.write(text)
        
        print(f"内容已保存到: {output_path}")
    except Exception as e:
        print(f"读取失败 {file_path}: {e}")
        import traceback
        traceback.print_exc()
    finally:
        if word:
            try:
                word.Quit()
            except Exception:
                pass
        pythoncom.CoUninitialize()


if __name__ == "__main__":
    base_dir = os.path.dirname(os.path.abspath(__file__))
    
    file_list = [
        (os.path.join(base_dir, "A-基于Spring Boot的周边交易系统的设计与实现开题报告.doc"),
         os.path.join(base_dir, "开题报告_内容.txt")),
        (os.path.join(base_dir, "基于Spring+Boot的周边交易系统的设计与实现-下载评阅稿.doc"),
         os.path.join(base_dir, "评阅稿_内容.txt")),
    ]
    
    import time
    read_single_doc(file_list[0][0], file_list[0][1])
    time.sleep(3)
    read_single_doc(
        os.path.join(base_dir, "评阅稿.doc"),
        file_list[1][1]
    )
    
    print("\n全部完成！")
