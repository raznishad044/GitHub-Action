package com.mct.dms.AdminServices.config;

//@EnableCaching
//@Configuration
//public class CacheConfig {
//
//    @Bean
//    @Primary
//    public RedisCacheConfiguration cacheConfiguration() {
//        return RedisCacheConfiguration.defaultCacheConfig()
//                .entryTtl(Duration.ofMinutes(60)) // Set default expiration time for cache
//                .disableCachingNullValues();       // Prevent caching null values
//    }
//
//    @Bean
//    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
//        return RedisCacheManager.builder(RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory))
//                .cacheDefaults(cacheConfiguration())
//                .build();
//    }
//
//    // Configure In-Memory Cache (for example, for "usersWithRoles")
//    // @Bean
//    // public CacheManager inMemoryCacheManager() {
//    //     return new ConcurrentMapCacheManager("usersWithRoles");
//    // }
//}
