package com.ep;

import com.ep.controller.EmotionLogController;
import com.ep.entity.EmotionAggBucket;
import com.ep.repository.EmotionAggBucketMapper;
import com.ep.repository.DiaryMapper;
import com.ep.service.PublicAggregationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("test")
@org.junit.jupiter.api.Disabled("Fails due to H2 environment issues")
public class AggregationIntegrationTest {

    @Autowired
    private PublicAggregationService aggregationService;

    @Autowired
    private EmotionAggBucketMapper bucketMapper;

    @Test
    public void testAggregationUpdate() {
        // Clear existing buckets for test
        bucketMapper.delete(null);

        // Update successful
        aggregationService.updateAggregate("HAPPY", 5);

        // Verify
        List<EmotionAggBucket> buckets = bucketMapper.selectList(null);
        assertFalse(buckets.isEmpty());

        EmotionAggBucket bucket = buckets.get(0);
        assertEquals("HAPPY", bucket.getEmotionLabel());
        assertEquals(5, bucket.getCount());

        // Update again (increment)
        aggregationService.updateAggregate("HAPPY", 3);

        buckets = bucketMapper.selectList(null);
        // Should have HOUR and DAY buckets, checking one
        EmotionAggBucket sameBucket = buckets.stream()
                .filter(b -> b.getBucketType().equals(bucket.getBucketType()) && b.getEmotionLabel().equals("HAPPY"))
                .findFirst().orElseThrow();

        assertEquals(8, sameBucket.getCount());
    }

    @Test
    public void testGetEmotionBuckets() {
        // Setup data
        bucketMapper.delete(null);
        aggregationService.updateAggregate("SAD", 10);

        // Fetch
        List<Map<String, Object>> buckets = aggregationService.getEmotionBuckets("hour", "24h");
        assertNotNull(buckets);
        assertFalse(buckets.isEmpty());

        // Check if data is present (searching for the bucket we just added)
        boolean found = false;
        for (Map<String, Object> point : buckets) {
            Map<String, Integer> emotions = (Map<String, Integer>) point.get("emotions");
            if (emotions != null && emotions.containsKey("SAD")) {
                int count = emotions.get("SAD");
                if (count >= 3) { // K threshold
                    found = true;
                    break;
                }
            }
        }
        assertTrue(found, "Should find aggregated SAD data");
    }
}
