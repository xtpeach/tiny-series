import os
import time
import subprocess
import sys

# 占用的目录路径
folder_path = r"C:\test\log"
# 占用的文件路径
lock_file_path = os.path.join(folder_path, "lockfile.lock")
# 占用脚本的路径（假设脚本保存为 lock_script.py）
script_path = os.path.abspath(__file__)

def occupy_directory():
    """占用目录的函数"""
    try:
        print(f"占用目录: {folder_path}")
        while True:
            # 打开文件并持续写入数据（保持文件处于打开状态）
            with open(lock_file_path, "a") as lock_file:
                lock_file.write("This directory is locked by a Python script.\n")
                lock_file.flush()  # 确保数据写入磁盘
            time.sleep(1)  # 每隔1秒写入一次
    except Exception as e:
        print(f"占用脚本发生错误: {e}")
        time.sleep(5)  # 等待5秒后重启

def restart_script():
    """重启占用脚本的函数"""
    while True:
        try:
            # 启动占用脚本
            process = subprocess.Popen([sys.executable, script_path])
            process.wait()  # 等待进程结束
            print(f"占用脚本已终止，正在重启...")
        except Exception as e:
            print(f"重启脚本时发生错误: {e}")
        time.sleep(1)  # 等待1秒后重试

if __name__ == "__main__":
    # 确保目录存在
    if not os.path.exists(folder_path):
        os.makedirs(folder_path)
        print(f"文件夹 {folder_path} 已创建。")

    # 如果是主脚本，启动占用；否则启动守护进程
    if "--daemon" not in sys.argv:
        occupy_directory()
    else:
        restart_script()