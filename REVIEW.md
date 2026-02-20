# 项目代码Review报告

**项目**: 古诗词英文学习库生成工具 V3  
**Review日期**: 2026-02-20  
**评审人**: CodeForge

---

## 一、严重问题 (Critical)

### 1.1 PoemServiceImpl 属性映射不完整
```java
// createPoem 和 updatePoem 方法只有注释，没有实际映射
public Poem createPoem(PoemEditDTO dto) {
    Poem poem = new Poem();
    // 映射属性...  ❌ 没有实现！
    poemMapper.insert(poem);
    return poem;
}
```
**影响**: 创建和更新诗歌功能完全不可用  
**建议**: 实现完整的DTO到Entity映射

### 1.2 RuntimeException 无全局处理
```java
if (poem == null) {
    throw new RuntimeException("诗歌不存在");  // ❌ 应该用自定义异常
}
```
**影响**: 返回500错误，错误信息暴露实现细节  
**建议**: 创建 `PoemNotFoundException` 并用 `@ExceptionHandler` 统一处理

### 1.3 LLM API 调用被注释，实际总是返回 mock 数据
```java
// 实际API调用
// String url = baseUrl + "/v1/chat/completions";
// ...
return mockReviewResponse();  // ❌ 永远返回mock
```
**影响**: AI 功能无法真正工作  
**建议**: 取消注释实现真正的API调用

---

## 二、高优先级 (High)

### 2.1 缺少分页查询实现
```java
// PoemController.listPoems
public ResponseEntity<List<Poem>> listPoems(...) {
    // 实现分页查询  ❌ 返回空列表
    return ResponseEntity.ok(List.of());
}
```

### 2.2 免费诗歌数量校验缺失
```java
// PoemEdit.vue 中有校验，但后端没有
poem.setIsFree(form.isFree);  // ❌ 没有检查是否超过5首
```

### 2.3 批量任务没有真正的异步执行
```java
@Async  // 需要 @EnableAsync 在启动类
public void executeBatchGenerateAsync(...) { }
```
**检查**: PoetryApplication 已有 `@EnableAsync`，但事务和异常处理需要完善

### 2.4 缺少 Rate Limiting
批量请求没有限制，可能触发 LLM API 限流

---

## 三、中等优先级 (Medium)

### 3.1 Mapper 接口使用了错误的语法
```java
// EntityMappers.java - 一个文件多个 @Mapper 声明
@Mapper public interface PoetMapper extends BaseMapper<Poet> {}
@Mapper public interface TagMapper extends BaseMapper<Tag> {}  // ❌ 应该分开
```
**建议**: 拆分为单独的接口文件

### 3.2 DTO 字段与 Entity 不匹配
```java
// PoemEditDTO vs Poem
private List<String> keywords;        // DTO 是 List
// keywords 在 Poem 中是 String (JSON)  ❌ 类型不一致
```

### 3.3 缺少输入校验
```java
@PostMapping
public ResponseEntity<Poem> createPoem(@RequestBody PoemEditDTO dto) {
    // ❌ 没有 @Valid 注解和校验注解
}
```

### 3.4 LLM 响应解析脆弱
```java
// 如果LLM返回格式稍有不同就会失败
return objectMapper.readValue(response, LlmReviewResponse.class);
```
**建议**: 添加重试机制和更健壮的解析

### 3.5 拼音生成依赖LLM，效率低
```java
// 应该使用专业拼音库 (如 pinyin4j)
String prompt = "请为以下古诗词生成带声调的数字拼音...";  // ❌ 贵且慢
```

---

## 四、低优先级 (Low)

### 4.1 前端 API 错误处理不完善
```typescript
// api/index.ts
async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const res = await fetch(...)
  if (!res.ok) {
    throw new Error(`请求失败: ${res.status}`)  // ❌ 没有区分 401/403/404
  }
  return res.json()  // ❌ 没有检查 Content-Type
}
```

### 4.2 前端路由缺少权限控制
所有页面都可以直接访问，没有登录拦截

### 4.3 前后端字段命名不一致
- 后端: `titleCn`, `titleEn`
- 前端 types: `titleCn`, `titleEn` ✓ (一致)

### 4.4 缺少审计日志
关键操作没有记录操作人、操作时间

### 4.5 Settings.vue 页面为空
所有 API 调用都是 TODO

---

## 五、代码规范问题

### 5.1 常量硬编码
```java
// LlmServiceImpl
body.put("temperature", 0.7);  // ❌ 应该配置化
```

### 5.2 日志不完整
```java
log.info("调用LLM API，provider: {}", provider);  // 缺少请求内容、耗时
```

### 5.3 魔法数字
```java
dto.setRecent7DaysCount(poemMapper.countRecentDays(7));  // ❌ 7 应该常量
```

---

## 六、安全问题

### 6.1 API Key 明文配置
```yaml
llm:
  api-key: ${OPENAI_API_KEY:}  # ✅ 使用环境变量是对的，但...
```
需要在配置中明确说明如何设置

### 6.2 缺少 SQL 注入防护（虽然用了 MyBatis Plus）

### 6.3 文件上传没有大小限制
```yaml
file:
  max-size: 10MB  # ✅ 有配置，但后端没有实现
```

---

## 七、测试缺失

- ❌ 没有任何单元测试
- ❌ 没有任何集成测试
- ❌ 没有 E2E 测试

---

## 八、建议优先级

| 优先级 | 任务 | 预计工作量 |
|--------|------|-----------|
| P0 | 完成 DTO 映射 | 1h |
| P0 | 实现真正的 LLM API 调用 | 2h |
| P1 | 添加全局异常处理 | 1h |
| P1 | 实现分页查询 | 2h |
| P2 | 免费诗歌数量校验 | 1h |
| P2 | 添加输入校验 | 2h |
| P3 | 完善前端错误处理 | 1h |
| P3 | 添加单元测试 | 4h |

---

## 总结

项目结构良好，架构清晰，但**功能实现不完整**，主要是：
1. 基础 CRUD 有框架但映射缺失
2. AI 功能只有 mock，无法真正使用
3. 缺少异常处理和输入校验

建议按优先级逐个修复上述问题。
