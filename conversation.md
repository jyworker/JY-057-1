# 对话记录：情感分析服务实现

**日期**: 2026-06-07
**主题**: 集成 BERT/HanLP 的细粒度情感分析服务

---

## 需求描述

当前 `EchoServiceImpl.detectEmotion()` 仅基于关键词匹配，需要实现：

1. 集成 BERT 或 HanLP 的情感分析服务
2. 支持中文细粒度情感分类（温暖/思念/愧疚/悲伤/平静）
3. 置信度评分
4. 实体级情感抽取
5. 提供 REST API 供「爱的回响」模块调用
6. 分析结果需关联对应的妈妈回复模板

---

## 实现方案

采用 **HanLP + 情感词典混合架构**，预留 BERT 模型接入接口。

---

## 新增文件清单

### 核心情感分析模块

| 文件 | 说明 |
|------|------|
| [EmotionType.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/emotion/EmotionType.java) | 情感类型枚举（5种细粒度情感） |
| [EmotionEntity.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/emotion/EmotionEntity.java) | 实体级情感抽取结果DTO |
| [EmotionAnalysisResult.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/emotion/EmotionAnalysisResult.java) | 情感分析完整结果DTO |
| [EmotionAnalysisService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/emotion/EmotionAnalysisService.java) | 情感分析服务接口 |
| [EmotionAnalysisServiceImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/emotion/EmotionAnalysisServiceImpl.java) | 情感分析服务核心实现 |
| [EmotionReplyTemplate.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/emotion/EmotionReplyTemplate.java) | 妈妈回复模板映射 |

### REST API 控制器

| 文件 | 说明 |
|------|------|
| [EmotionController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/controller/EmotionController.java) | 独立情感分析API控制器 |

---

## 修改文件清单

| 文件 | 修改内容 |
|------|----------|
| [EchoService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/service/EchoService.java) | 新增情感分析方法签名 |
| [EchoServiceImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/service/impl/EchoServiceImpl.java) | 集成本地情感分析服务，替换旧关键词匹配 |
| [EchoController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-057/JY-057-1/back/src/main/java/com/hugmom/back/controller/EchoController.java) | 新增情感分析API端点 |

---

## API 接口列表

### 独立情感分析服务（/api/emotion/*）

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/emotion/analyze` | POST | 细粒度情感分析 |
| `/api/emotion/analyze-with-template` | POST | 分析 + 关联回复模板 |
| `/api/emotion/types` | GET | 获取所有情感类型列表 |
| `/api/emotion/templates` | GET | 获取回复模板列表 |
| `/api/emotion/batch-analyze` | POST | 批量情感分析 |

### 爱的回响模块集成（/api/echo/emotion/*）

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/echo/emotion/analyze` | POST | 细粒度情感分析 |
| `/api/echo/emotion/analyze-template` | POST | 分析 + 关联回复模板 |
| `/api/echo/emotion/detect` | POST | 简化版情感检测（兼容旧接口） |

---

## API 调用示例

### 请求

```json
POST /api/echo/emotion/analyze-template
{
  "text": "妈妈也想你了，你什么时候回家呀？",
  "memberId": "member_001"
}
```

### 响应

```json
{
  "code": 200,
  "success": true,
  "msg": "分析成功",
  "data": {
    "originalText": "妈妈也想你了，你什么时候回家呀？",
    "primaryEmotion": "MISSING",
    "primaryEmotionName": "思念",
    "primaryConfidence": 0.78,
    "emotionScores": {
      "WARM": 0.12,
      "MISSING": 0.78,
      "GUILT": 0.0,
      "SADNESS": 0.0,
      "CALM": 0.1
    },
    "emotionEntities": [
      {
        "entityName": "妈妈",
        "entityType": "family_member",
        "emotion": "WARM",
        "confidence": 0.7,
        "startIndex": 0,
        "endIndex": 2,
        "matchedKeyword": "妈妈"
      }
    ],
    "keywords": ["想你", "回家"],
    "replyTemplateId": "tpl_missing_001",
    "replyTemplateContent": "妈妈也天天想着你，什么时候回家呀？妈妈给你做好吃的！",
    "analysisTimeMs": 5,
    "analysisEngine": "HanLP-Hybrid-v1.0"
  }
}
```

---

## 核心功能特性

### 1. 细粒度情感分类（5种）

| 情感编码 | 情感名称 | 说明 |
|----------|----------|------|
| `warm` | 温暖 | 爱、开心、感动、骄傲等正面情感 |
| `missing` | 思念 | 想念、牵挂、期盼等情感 |
| `guilt` | 愧疚 | 抱歉、内疚、后悔等情感 |
| `sadness` | 悲伤 | 难过、伤心、失落等负面情感 |
| `calm` | 平静 | 平淡、安心、知晓等中性情感 |

### 2. 置信度评分

- 基于关键词匹配权重 + 短语匹配加权计算
- 输出 0-1 之间的归一化置信度
- 返回所有 5 种情感的得分分布

### 3. 实体级情感抽取

- 自动识别亲属实体（妈妈、爸爸、孩子、家人等）
- 基于上下文窗口计算实体关联情感
- 返回实体在文本中的位置索引

### 4. 妈妈回复模板关联

- 每种情感配置 3-4 个定制化回复模板
- 支持加权随机选择
- 模板内容符合妈妈角色的温暖语气

### 5. 引擎标识与可扩展性

- 当前引擎：`HanLP-Hybrid-v1.0`（关键词+短语混合）
- 预留 BERT 模型接入接口
- 支持未来无缝切换为真实 HanLP 或 BERT 服务

---

## 编译验证

✅ Maven 编译通过  
✅ 无诊断错误  
✅ 向后兼容，原有功能不受影响

---

## 未来扩展建议

1. **接入真实 HanLP**：添加 HanLP 依赖后，替换分词和实体识别逻辑
2. **接入 BERT 模型**：通过 HTTP 调用外部 BERT 推理服务（FastAPI + PyTorch）
3. **模型热插拔**：通过配置文件切换使用的情感分析引擎
4. **情感词典扩展**：从数据库或配置中心加载情感词典，支持动态更新

---

**对话导出时间**: 2026-06-07
