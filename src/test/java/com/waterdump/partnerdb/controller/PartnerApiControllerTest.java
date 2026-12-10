package com.waterdump.partnerdb.controller;

import com.waterdump.partnerdb.domain.Partner;
import com.waterdump.partnerdb.service.PartnerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc   // 서버를 띄우지 않고 가짜 요청(MockMvc)으로 API를 호출
@Transactional          // 테스트에서 넣은 업체는 끝나면 되돌림
class PartnerApiControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    PartnerService partnerService;

    private Long registerSample() {
        Partner p = new Partner();
        p.setName("API테스트상사");
        p.setEmail("api-test@example.com");
        p.setMobile("010-0000-0000");
        p.setAddress("서울시 테스트구");
        p.setCategory("진행");
        return partnerService.register(p);
    }

    @Test
    void 업체_하나를_JSON으로_돌려준다() throws Exception {
        Long id = registerSample();

        mockMvc.perform(get("/api/partners/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("API테스트상사"))
                .andExpect(jsonPath("$.email").value("api-test@example.com"));
    }

    @Test
    void 휴대전화와_주소는_API로_내보내지_않는다() throws Exception {
        Long id = registerSample();

        mockMvc.perform(get("/api/partners/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mobile").doesNotExist())
                .andExpect(jsonPath("$.address").doesNotExist());
    }

    @Test
    void 없는_번호를_요청하면_404를_돌려준다() throws Exception {
        mockMvc.perform(get("/api/partners/" + Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void 검색어로_찾은_업체가_목록에_나온다() throws Exception {
        registerSample();

        mockMvc.perform(get("/api/partners").param("keyword", "API테스트"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("API테스트상사"));
    }
}
