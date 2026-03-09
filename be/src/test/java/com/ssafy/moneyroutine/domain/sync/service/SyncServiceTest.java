package com.ssafy.moneyroutine.domain.sync.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ssafy.moneyroutine.domain.account.repository.AccountRepository;
import com.ssafy.moneyroutine.domain.card.repository.CardRepository;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.domain.sync.dto.request.SyncRequestDto;
import com.ssafy.moneyroutine.domain.sync.dto.response.SyncResponseDto;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.ssafy.SsafyApiClient;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class SyncServiceTest {

    @InjectMocks
    private SyncService syncService;

    @Mock
    private SsafyApiClient ssafyApiClient;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private CardRepository cardRepository;
    @Mock
    private TransactionRepository transactionRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private Member member;
    private SyncRequestDto request;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .email("test@ssafy.com")
                .password("encoded-password")
                .nickname("tester")
                .build();
        ReflectionTestUtils.setField(member, "id", 1L);
        ReflectionTestUtils.setField(member, "ssafyUserKey", "test-user-key");

        request = new SyncRequestDto();
        ReflectionTestUtils.setField(request, "startDate", LocalDate.of(2026, 1, 1));
        ReflectionTestUtils.setField(request, "endDate", LocalDate.of(2026, 3, 1));
    }

    @Test
    @DisplayName("동기화 성공 - 계좌/카드 없는 경우 0건 처리")
    void syncAll_emptyAccountsAndCards_returnsZero() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));

        ObjectNode emptyResponse = objectMapper.createObjectNode();
        given(ssafyApiClient.getAccountList(anyString())).willReturn(emptyResponse);
        given(ssafyApiClient.getCardList(anyString())).willReturn(emptyResponse);

        // when
        SyncResponseDto result = syncService.syncAll(1L, request);

        // then
        assertThat(result.getSyncedTransactions()).isEqualTo(0);
        assertThat(result.getNewTransactions()).isEqualTo(0);
        assertThat(result.getSyncedAt()).isNotNull();
    }

    @Test
    @DisplayName("동기화 성공 - 카드 거래내역 신규 저장")
    void syncAll_newCardTransactions_savedCorrectly() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));

        // 계좌 없음
        ObjectNode noAccount = objectMapper.createObjectNode();
        given(ssafyApiClient.getAccountList(anyString())).willReturn(noAccount);

        // 카드 1개
        ObjectNode cardListResponse = objectMapper.createObjectNode();
        ArrayNode cardArray = objectMapper.createArrayNode();
        ObjectNode card = objectMapper.createObjectNode();
        card.put("cardNo", "1234567890123456");
        card.put("cvc", "123");
        card.put("cardName", "테스트카드");
        card.put("cardIssuerName", "테스트카드사");
        card.put("withdrawalAccountNo", "0011234567890");
        card.put("cardExpiryDate", "20300101");
        cardArray.add(card);
        cardListResponse.set("REC", cardArray);
        given(ssafyApiClient.getCardList(anyString())).willReturn(cardListResponse);
        given(cardRepository.findByMemberIdAndCardNo(anyLong(), anyString())).willReturn(Optional.empty());
        given(cardRepository.save(any())).willReturn(com.ssafy.moneyroutine.domain.card.entity.Card.builder()
                .member(member).cardNo("1234567890123456").cvc("123")
                .cardName("테스트카드").cardIssuer("테스트카드사")
                .withdrawalAccountNo("0011234567890").cardExpiryDate("20300101")
                .build());

        // 카드 거래내역 2건
        ObjectNode cardTxResponse = objectMapper.createObjectNode();
        ObjectNode rec = objectMapper.createObjectNode();
        ArrayNode txList = objectMapper.createArrayNode();
        ObjectNode tx1 = objectMapper.createObjectNode();
        tx1.put("transactionUniqueNo", "TX001");
        tx1.put("categoryId", "CG-9ca85f66311a23d");
        tx1.put("merchantName", "스타벅스");
        tx1.put("transactionDate", "20260101");
        tx1.put("transactionTime", "100000");
        tx1.put("transactionBalance", 5500);
        ObjectNode tx2 = objectMapper.createObjectNode();
        tx2.put("transactionUniqueNo", "TX002");
        tx2.put("categoryId", "CG-9ca85f66311a23d");
        tx2.put("merchantName", "배달의민족");
        tx2.put("transactionDate", "20260102");
        tx2.put("transactionTime", "190000");
        tx2.put("transactionBalance", 24500);
        txList.add(tx1);
        txList.add(tx2);
        rec.set("transactionList", txList);
        cardTxResponse.set("REC", rec);
        given(ssafyApiClient.getCardTransactions(anyString(), anyString(), anyString(), anyString(), anyString()))
                .willReturn(cardTxResponse);
        given(transactionRepository.existsByMemberIdAndTransactionUniqueNo(anyLong(), anyString()))
                .willReturn(false);

        // when
        SyncResponseDto result = syncService.syncAll(1L, request);

        // then
        assertThat(result.getSyncedTransactions()).isEqualTo(2);
        assertThat(result.getNewTransactions()).isEqualTo(2);
        verify(transactionRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("동기화 실패 - 회원 없음")
    void syncAll_memberNotFound_throwsBusinessException() {
        // given
        given(memberRepository.findById(99L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> syncService.syncAll(99L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_MEMBER.getMessage());
    }

    @Test
    @DisplayName("동기화 실패 - SSAFY userKey 미등록")
    void syncAll_noUserKey_throwsBusinessException() {
        // given
        Member noKeyMember = Member.builder()
                .email("nokey@ssafy.com")
                .password("pw")
                .nickname("nokey")
                .build();
        ReflectionTestUtils.setField(noKeyMember, "id", 2L);
        given(memberRepository.findById(2L)).willReturn(Optional.of(noKeyMember));

        // when & then
        assertThatThrownBy(() -> syncService.syncAll(2L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.SSAFY_USER_KEY_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("동기화 실패 - 시작일이 종료일 이후")
    void syncAll_invalidDateRange_throwsBusinessException() {
        // given - 날짜 검증은 memberRepository 조회 전에 수행되므로 stub 불필요
        SyncRequestDto invalidRequest = new SyncRequestDto();
        ReflectionTestUtils.setField(invalidRequest, "startDate", LocalDate.of(2026, 3, 1));
        ReflectionTestUtils.setField(invalidRequest, "endDate", LocalDate.of(2026, 1, 1));

        // when & then
        assertThatThrownBy(() -> syncService.syncAll(1L, invalidRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.SYNC_INVALID_DATE_RANGE.getMessage());
    }

    @Test
    @DisplayName("중복 거래내역은 저장하지 않음")
    void syncAll_duplicateTransactions_notSaved() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        ObjectNode noAccount = objectMapper.createObjectNode();
        given(ssafyApiClient.getAccountList(anyString())).willReturn(noAccount);

        ObjectNode cardListResponse = objectMapper.createObjectNode();
        ArrayNode cardArray = objectMapper.createArrayNode();
        ObjectNode card = objectMapper.createObjectNode();
        card.put("cardNo", "1234567890123456");
        card.put("cvc", "123");
        card.put("cardName", "테스트카드");
        card.put("cardIssuerName", "테스트카드사");
        card.put("withdrawalAccountNo", "0011234567890");
        card.put("cardExpiryDate", "20300101");
        cardArray.add(card);
        cardListResponse.set("REC", cardArray);
        given(ssafyApiClient.getCardList(anyString())).willReturn(cardListResponse);
        given(cardRepository.findByMemberIdAndCardNo(anyLong(), anyString())).willReturn(Optional.empty());
        given(cardRepository.save(any())).willReturn(com.ssafy.moneyroutine.domain.card.entity.Card.builder()
                .member(member).cardNo("1234567890123456").cvc("123")
                .cardName("테스트카드").cardIssuer("테스트카드사")
                .withdrawalAccountNo("0011234567890").cardExpiryDate("20300101")
                .build());

        ObjectNode cardTxResponse = objectMapper.createObjectNode();
        ObjectNode rec = objectMapper.createObjectNode();
        ArrayNode txList = objectMapper.createArrayNode();
        ObjectNode tx1 = objectMapper.createObjectNode();
        tx1.put("transactionUniqueNo", "TX_EXISTING");
        tx1.put("transactionDate", "20260101");
        tx1.put("transactionTime", "100000");
        tx1.put("transactionBalance", 5500);
        txList.add(tx1);
        rec.set("transactionList", txList);
        cardTxResponse.set("REC", rec);
        given(ssafyApiClient.getCardTransactions(anyString(), anyString(), anyString(), anyString(), anyString()))
                .willReturn(cardTxResponse);
        given(transactionRepository.existsByMemberIdAndTransactionUniqueNo(anyLong(), anyString()))
                .willReturn(true); // 이미 존재

        // when
        SyncResponseDto result = syncService.syncAll(1L, request);

        // then
        assertThat(result.getSyncedTransactions()).isEqualTo(1);
        assertThat(result.getNewTransactions()).isEqualTo(0);
        verify(transactionRepository, never()).saveAll(anyList());
    }
}
