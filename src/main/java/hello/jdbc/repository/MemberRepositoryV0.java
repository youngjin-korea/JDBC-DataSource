package hello.jdbc.repository;

import hello.jdbc.connection.DBConnectionUtil;
import hello.jdbc.domain.Member;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;

@Slf4j
public class MemberRepositoryV0 {

    public Member save(Member member) throws SQLException {
        String sql = "insert into member(member_id, money) values (?, ?)";

        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, member.getMemberId());
            pstmt.setInt(2, member.getMoney());
            pstmt.executeUpdate();
            return member;
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            close(con, pstmt, null);
        }

    }

    /**
     * memberId를 받아서 member 테이블을 조회하는 메서드
     *
     * @param memberId
     * @return member
     * @throws SQLException
     */
    public Member findById(String memberId) throws SQLException {
        // 데이터 조회를 위한 쿼리 작성
        String sql = "select * from member where member_id = ?";

        // finally에서 리소스 종료를 위해 try catch 문 밖에 참조변수 생성 및 null 로 초기화
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            // 공통 메서드로 뺀 getConnection() 에서 Connection을 획득
            con = getConnection();
            // 획득한 connection에서 prepareStatement메서드에 sql문을 넘겨서 PreparedStatement 인스턴스 획득
            pstmt = con.prepareStatement(sql);
            // 획득한 preparedStatement에 인자에 조회할 id 입력
            pstmt.setString(1, memberId);

            // executeQuery()로 조회한 결과를 ResultSet 인스턴스로 받음
            rs = pstmt.executeQuery();

            // id로 조회여서 결과가 1건 혹은 0건이여서 if 문으로 실행, findAll이면 while문 사용
            if (rs.next()) {
                // 조회 결과를 담을 인스턴스 생성후 setter로 현재 ResultSet 인스턴스의 getString(컬럼명) 등으로 타입과 컬럼명을 맞춰서 값 넣어줌
                Member member = new Member();
                member.setMemberId(rs.getString("member_id"));
                member.setMoney(rs.getInt("money"));
                // 조회한 값을 세팅이 완료된 객체를 리턴함.
                return member;
            } else {
                // ResultSet에 값이 없을 경우 예외 발생
                throw new NoSuchElementException("member not found memberId= " + memberId);
            }

        } catch (SQLException e) {
            // SQLException예외 발생시 다시 밖으로 던짐
            log.error("db error", e);
            throw e;
        } finally {
            // 공통으로 뺀 close 메서드에서 각각의 자원이 null이 아니면 생성한 역순으로 자원을 닫음
            close(con, pstmt, rs);
        }
    }

    public void update(String memberId, int money) throws SQLException {
        String sql = "update member set money = ? where member_id = ?";

        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = getConnection();
            // SQLException 발생
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, money);
            pstmt.setString(2, memberId);

            int resultSize = pstmt.executeUpdate();
            log.info("resultSize={}", resultSize);
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            // close 에서 넘어온 SQLException은 메서드 시그니처 레벨로 외부에 던짐
            close(con, pstmt, null);
        }
    }

    public void delete(String memberId) throws SQLException {
        String sql = "delete from member where member_id = ?";

        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, memberId);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            close(con, pstmt, null);
        }
    }

    private void close(Connection con, PreparedStatement pstmt, ResultSet rs) throws SQLException {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                log.error("error", e);
            }
        }

        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                log.error("error", e);
            }
        }

        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                log.error("error", e);
            }
        }
    }

    private Connection getConnection() {
        return DBConnectionUtil.getConnection();
    }
}
