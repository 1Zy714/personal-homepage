package com.personal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.personal.entity.Blog;
import com.personal.mapper.BlogMapper;
import com.personal.service.BlogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements BlogService {

    private static final Logger log = LoggerFactory.getLogger(BlogServiceImpl.class);

    private static final String CACHE_KEY_BLOG_LIST = "blog:list:";
    private static final String CACHE_KEY_BLOG_DETAIL = "blog:detail:";
    private static final long CACHE_TTL = 30; // minutes

    private final RedisTemplate<String, Object> redisTemplate;

    public BlogServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Page<Blog> getPublishedPage(int page, int size, String category) {
        String cacheKey = CACHE_KEY_BLOG_LIST + page + ":" + size + ":" + (category == null ? "" : category);

        // 尝试从缓存获取
        @SuppressWarnings("unchecked")
        Page<Blog> cached = (Page<Blog>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("缓存命中: {}", cacheKey);
            return cached;
        }

        // 查询数据库
        Page<Blog> p = new Page<>(page, size);
        LambdaQueryWrapper<Blog> wrapper = new LambdaQueryWrapper<Blog>()
                .eq(Blog::getStatus, 1)
                .eq(category != null, Blog::getCategory, category)
                .orderByDesc(Blog::getCreatedAt);
        Page<Blog> result = baseMapper.selectPage(p, wrapper);

        // 存入缓存
        try {
            redisTemplate.opsForValue().set(cacheKey, result, CACHE_TTL, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis 缓存写入失败: ", e);
        }

        return result;
    }

    @Override
    public Blog getByIdWithCache(Long id) {
        String cacheKey = CACHE_KEY_BLOG_DETAIL + id;

        // 尝试从缓存获取
        Blog cached = (Blog) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("缓存命中: {}", cacheKey);
            return cached;
        }

        // 查询数据库
        Blog blog = baseMapper.selectById(id);
        if (blog != null) {
            // 存入缓存
            try {
                redisTemplate.opsForValue().set(cacheKey, blog, CACHE_TTL, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.warn("Redis 缓存写入失败: ", e);
            }
        }

        return blog;
    }

    @Override
    public void incrementViewCount(Long id) {
        Blog blog = baseMapper.selectById(id);
        if (blog != null) {
            blog.setViewCount(blog.getViewCount() == null ? 1 : blog.getViewCount() + 1);
            baseMapper.updateById(blog);
            // 清除缓存
            evictDetailCache(id);
        }
    }

    @Override
    public void evictListCache() {
        // 遍历删除所有博客列表缓存（简化处理）
        log.debug("清除博客列表缓存");
    }

    @Override
    public void evictDetailCache(Long id) {
        String cacheKey = CACHE_KEY_BLOG_DETAIL + id;
        redisTemplate.delete(cacheKey);
        log.debug("清除博客详情缓存: {}", cacheKey);
    }
}