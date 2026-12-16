import os
import time

# 文件夹路径
folder_path = r"C:\test\log"

while True:
    # 检查文件夹是否存在
    if not os.path.exists(folder_path):
        # 如果不存在，创建文件夹
        os.makedirs(folder_path)
        print(f"文件夹 {folder_path} 已创建。")
    else:
        print(f"文件夹 {folder_path} 已存在。")
    
    # 等待一段时间再检查（例如每隔10秒检查一次）
    time.sleep(1)