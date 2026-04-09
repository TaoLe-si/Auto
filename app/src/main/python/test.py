import time
from PIL import Image
import numpy as np
from paddleocr import PaddleOCR
import os
import re

os.environ['MKLDNN_DISABLE'] = '1'
os.environ['PADDLE_DISABLE_MKLDNN'] = '1'


def get_curtime(time_format="%Y-%m-%d %H:%M:%S"):
    curTime = time.localtime()
    curTime = time.strftime(time_format, curTime)
    return curTime

def ocr_img_text(path="./screen.jpg", save=False):
    '''
    图像文字识别
    :param path:图片路径（空字符串则截图）
    :param save:是否把结果保存成图片
    :return:result（结构化识别结果）, img_path（保存的图片路径）
    '''

    result = None
    img_path = f"./{get_curtime('%Y%m%d%H%M%S')}_ocr_result.jpg"

    try:
        if path == "":
            pass
        else:
            # 检查文件是否存在
            if not os.path.exists(path):
                print(f"错误：未找到图片文件 {path}")
                return None, None
            # 读取本地图片并转为np.array
            image = Image.open(path).convert('RGB')
            image = np.array(image)
    except Exception as e:
        print(f"图片加载失败：{e}")
        return None, None
    try:
        ocr = PaddleOCR(
            lang="ch",
            use_angle_cls=False,
            enable_mkldnn=False,
            text_recognition_batch_size = 4,
            textline_orientation_batch_size = 8,
            use_doc_orientation_classify = False,
            use_doc_unwarping = False
        )
    except Exception as e:
        print(f"OCR初始化失败：{e}")
        return None, None

    # 执行OCR识别
    try:
        result = ocr.ocr(image)

        if not result:
            print("警告：OCR识别结果为空")
            return result, img_path
    except Exception as e:
        print(f"OCR识别出错：{e}")
        return None, None

    if save is True and result:
        for line in result:
            line.save_to_img(save_path=img_path)
            line.save_to_json("./result.json")
            print(f"可视化图片已保存至：{img_path}")

    return result, img_path


def ocr_get_txt_pos(path="", text="", save=False):
    '''
    获取文字与位置对应map
    :param path:图片路径，图片路径为空则默认获取当前屏幕截图
    :param text: 筛选需要查找的内容，匹配所有位置
    :return:list
    '''

    result, img_path = ocr_img_text(path, save)
    poslist = result[0].get('rec_polys')
    textlist = result[0].get('rec_texts')
    find_txt_pos = []

    if text == "":
        find_txt_pos = result
    else:
        for i in range(len(poslist)):
            if re.match(text, textlist[i]):
                find_txt_pos.append(poslist[i])
    return find_txt_pos

#path="C:\\Users\\25843\\Desktop\\screen.jpg", text="跳过5s", save=False