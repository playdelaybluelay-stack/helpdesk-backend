# On-premises 3-Tier Infrastructure

> **개인 프로젝트** | 아키텍처 설계부터 구축까지 단독 수행 | 2025.10 ~ 2025.11 (3주)

VMware 가상화 환경에서 VM 5대와 라우터 5대로 구성된  
고가용성 On-premises 3-Tier 아키텍처를 설계하고 구축했습니다.

## 핵심 성과

| 지표 | 내용 |
|------|------|
| 인프라 규모 | VM 5대 + 라우터 5대, 4개 티어 네트워크 분리 |
| 고가용성 | HAProxy failover 테스트: Primary 다운 시 Secondary 자동 전환 확인 |
| DB 복제 | MySQL 비동기 복제 구성 (복제 지연 ~5분) |
| 라우팅 | OSPF 기반 동적 라우팅으로 수평 확장 대비 |

## 아키텍처

<!-- 아키텍처 다이어그램을 여기에 삽입 -->
<!-- ![architecture](docs/architecture.png) -->

```
[Internet]
    │
[Router A] ─── 외부 트래픽 전담
    │
[Router B] ─── 내부 트래픽 분산 (2차 방어선)
    ├── [Router C] ── Web Tier (Nginx × 2, HAProxy LB)
    ├── [Router D] ── WAS Tier (Spring Boot × 2, HAProxy LB)
    └── [Router E] ── DB Tier  (MySQL Primary/Replica)
                      Shared   (BIND9 DNS, NFS)
```

**설계 원칙:**
- 라우터 A 하나로 각 티어를 직접 연결할 수도 있으나, 라우터 B를 추가 배치해 2차 방어선으로 기능하게끔 구성
- 라우터 A는 외부 트래픽 전담, 라우터 B는 내부 트래픽 분산 전담으로 워크로드 병목 방지
- WAS Tier를 Stateless로 설계하여 수평 확장 용이

## 기술적 의사결정

| 결정 | 선택 | 대안 | 선택 이유 |
|------|------|------|-----------|
| 로드밸런서 | HAProxy | Nginx LB | L4/L7 동시 지원, 세밀한 헬스체크 설정이 가능하여 Web/WAS 이중화에 적합 |
| 라우팅 | OSPF (동적) | 정적 라우팅 | 서버 증설 시 라우팅 테이블 수동 입력 불필요, 인터넷 경로 자동 전파로 확장성 확보 |
| DB 복제 | 비동기식 복제 | 동기식 복제 | Primary 쓰기 성능 유지하면서 읽기 부하 분산, 복제 지연(~5분)을 허용하는 트레이드오프 |
| 라우터 구조 | 2단계 (A→B→C,D,E) | 1단계 (A→C,D,E) | 보안(2차 방어선) + 트래픽 분리(외부/내부) |

## 구성 요소

| 티어 | VM | 역할 | 비고 |
|------|-----|------|------|
| Web | 2대 | Nginx 웹 서버 | HAProxy로 Active-Standby |
| WAS | 2대 | Spring Boot 앱 서버 | HAProxy로 부하 분산 |
| DB | 1대 (Primary + Replica) | MySQL | 비동기 복제 |
| Shared | (DB VM과 공유) | BIND9 DNS, NFS | 공통 자원 관리 |
| Network | 라우터 5대 | OSPF, ACL | Pnet 라우터 CLI |

## 애플리케이션

이 인프라 위에 **IT 헬프데스크 티켓 관리 시스템**을 배포했습니다.

- Frontend: React ([코드](https://github.com/playdelaybluelay-stack/helpdesk-frontend))
- Backend: Spring Boot + Java
- 원본: RameshMF의 Full Stack CRUD 앱을 Fork하여 헬프데스크 티켓 관리 용도로 전환

> 이 프로젝트의 핵심은 애플리케이션이 아닌 **인프라 아키텍처의 설계와 구축**입니다.

## 기술 스택

`VMware` `Vagrant` `Nginx` `HAProxy` `Spring Boot` `MySQL` `BIND9` `NFS` `React` `OSPF` `ACL`
