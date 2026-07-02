package com.personal.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.personal.entity.Blog;

public interface BlogService extends IService<Blog> {
    Page<Blog> getPublishedPage(int page, int size, String category);
    Blog getByIdWithCache(Long id);
    void incrementViewCount(Long id);
    void evictListCache();
    void evictDetailCache(Long id);
}
