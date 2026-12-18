package com.zaid.hafiza;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.zaid.hafiza.data.Repo;
import com.zaid.hafiza.util.ClipType;
import com.zaid.hafiza.util.TimeAgo;

import org.junit.Test;

public class ClipTypeTest {

    @Test
    public void detectsLinks() {
        assertEquals(ClipType.LINK, ClipType.detect("https://ar.wikipedia.org/wiki/x"));
        assertEquals(ClipType.LINK, ClipType.detect("www.example.ma"));
    }

    @Test
    public void detectsEmail() {
        assertEquals(ClipType.EMAIL, ClipType.detect("khadija.benali@example.ma"));
    }

    @Test
    public void detectsPhoneNumbers() {
        assertEquals(ClipType.NUMBER, ClipType.detect("+212 661 23 45 67"));
    }

    @Test
    public void detectsCode() {
        assertEquals(ClipType.CODE, ClipType.detect("npm run build --prod"));
    }

    @Test
    public void arabicProseIsText() {
        assertEquals(ClipType.TEXT, ClipType.detect("اجتماع الفريق الأحد الساعة 10:00 صباحاً"));
    }

    @Test
    public void sensitiveMarkers() {
        assertTrue(Repo.isSensitive("رمز التحقق 4417"));
        assertTrue(Repo.isSensitive("my password is x"));
        assertFalse(Repo.isSensitive("اجتماع الفريق"));
    }

    @Test
    public void relativeTimeUsesLatinDigits() {
        long now = 1_800_000_000_000L;
        assertEquals("قبل 6 دقيقة", TimeAgo.format(now - 6 * 60_000L, now));
        assertEquals("قبل ساعتين", TimeAgo.format(now - 2 * 3_600_000L, now));
        assertEquals("الآن", TimeAgo.format(now - 10_000L, now));
    }
}
