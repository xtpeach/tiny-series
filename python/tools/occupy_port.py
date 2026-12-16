import socket
import sys

def occupy_ports(ports):
    sockets = []
    try:
        for port in ports:
            # 创建一个 TCP/IP socket
            sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
            # 绑定到指定端口
            sock.bind(('0.0.0.0', port))
            # 开始监听（backlog 设置为 1）
            sock.listen(1)
            sockets.append(sock)
            print(f"端口 {port} 已被成功占用。")
        
        # 保持程序运行，直到用户手动终止
        print("所有端口已占用，按 Ctrl+C 退出...")
        while True:
            pass

    except Exception as e:
        print(f"无法占用端口: {e}")
    finally:
        # 关闭所有 socket
        for sock in sockets:
            sock.close()
        print("所有端口已释放。")

if __name__ == "__main__":
    # 定义要占用的端口列表
    ports = [28001, 28101, 28201, 28301,  28501, 28601, 28701, 28801, 28901]
    occupy_ports(ports)