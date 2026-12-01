package com.waterdump.partnerdb.service;

import com.waterdump.partnerdb.domain.Partner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional   // 테스트가 끝나면 넣은 데이터를 모두 되돌림 (실제 DB에 남지 않음)
class PartnerServiceTest {

    @Autowired
    PartnerService partnerService;

    private Partner partner(String name, String email, String category) {
        Partner p = new Partner();
        p.setName(name);
        p.setEmail(email);
        p.setCategory(category);
        return p;
    }

    @Test
    void 이메일이_없으면_표기가_달라도_같은_업체명은_막는다() {
        partnerService.register(partner("(주)중복테스트상사", "", ""));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> partnerService.register(partner("주식회사 중복테스트상사", "", "")));

        assertThat(e.getMessage()).contains("업체명 일치");
    }

    @Test
    void 이메일이_같으면_대소문자가_달라도_막는다() {
        partnerService.register(partner("이메일테스트A", "dup-test@example.com", ""));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> partnerService.register(partner("이메일테스트B", "DUP-TEST@example.com", "")));

        assertThat(e.getMessage()).contains("이메일 일치");
    }

    @Test
    void 구독취소_업체와_업체명이_같으면_막는다() {
        partnerService.register(partner("차단테스트상사", "", "구독취소"));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> partnerService.register(partner("(주)차단테스트상사", "new-block@example.com", "")));

        assertThat(e.getMessage()).contains("구독취소");
    }

    @Test
    void 업체명이_같아도_이메일이_다르면_다른_담당자로_등록된다() {
        partnerService.register(partner("담당자테스트상사", "kim@example.com", ""));

        assertDoesNotThrow(
                () -> partnerService.register(partner("담당자테스트상사", "lee@example.com", "")));

        assertThat(partnerService.search("담당자테스트상사")).hasSize(2);
    }

    @Test
    void 저장할_때_주식회사는_주로_바뀐다() {
        Long id = partnerService.register(partner("주식회사 이름정리테스트", "tidy@example.com", ""));

        Partner saved = partnerService.findOne(id).orElseThrow();
        assertThat(saved.getName()).isEqualTo("(주)이름정리테스트");
    }
}
