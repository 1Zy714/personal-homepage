package com.personal.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.personal.common.Result;
import com.personal.dto.BlogDTO;
import com.personal.entity.Blog;
import com.personal.service.BlogService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blog")
public class BlogController {

    private static final Logger log = LoggerFactory.getLogger(BlogController.class);

    private final BlogService blogService;

    public BlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    @GetMapping
    public Result<Page<Blog>> list(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String category) {
        log.info("查询博客列表: page={}, size={}, category={}", page, size, category);
        return Result.success(blogService.getPublishedPage(page, size, category));
    }

    @GetMapping("/{id}")
    public Result<Blog> getById(@PathVariable Long id) {
        log.info("查询博客详情: id={}", id);
        Blog blog = blogService.getByIdWithCache(id);
        if (blog == null) {
            return Result.error(404, "文章不存在");
        }
        // 异步增加浏览量
        blogService.incrementViewCount(id);
        blog.setViewCount(blog.getViewCount() == null ? 1 : blog.getViewCount() + 1);
        return Result.success(blog);
    }

    @PostMapping
    public Result<Blog> create(@Valid @RequestBody BlogDTO dto) {
        log.info("创建博客: title={}", dto.getTitle());
        Blog blog = new Blog();
        BeanUtils.copyProperties(dto, blog);
        blog.setViewCount(0);
        blogService.save(blog);
        blogService.evictListCache(); // 清除列表缓存
        return Result.success(blog);
    }

    @PutMapping("/{id}")
    public Result<Blog> update(@PathVariable Long id, @Valid @RequestBody BlogDTO dto) {
        log.info("更新博客: id={}", id);
        Blog blog = blogService.getById(id);
        if (blog == null) return Result.error(404, "文章不存在");
        BeanUtils.copyProperties(dto, blog);
        blog.setId(id);
        blogService.updateById(blog);
        blogService.evictDetailCache(id);
        blogService.evictListCache();
        return Result.success(blog);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除博客: id={}", id);
        blogService.removeById(id);
        blogService.evictDetailCache(id);
        blogService.evictListCache();
        return Result.success();
    }
}
