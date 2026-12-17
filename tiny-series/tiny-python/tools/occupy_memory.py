import sys

def consume_memory(size):
    # 创建一个字节列表来占用内存
    data = bytearray(size)
    try:
        while True:
            pass
    except KeyboardInterrupt:
        del data
        print("Memory released.")

if __name__ == "__main__":
    # 这里设置占用 1GB 的内存，你可以根据需要修改
    size =  1 * 1000 * 1024 * 1024
    print(f"Going to consume {size / (1024 * 1024)} MB of memory.")
    consume_memory(size)