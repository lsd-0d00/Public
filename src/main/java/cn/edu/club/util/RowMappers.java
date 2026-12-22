package cn.edu.club.util;

import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.BeanProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.ResultSetHandler;

import java.beans.PropertyDescriptor;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/** DBUtils 行映射：在默认 Bean 映射基础上增加下划线列名、枚举与 LocalDateTime 字段的转换 */
public final class RowMappers {

    private static final int NOT_FOUND = -1;

    private static final BeanProcessor PROCESSOR = new BeanProcessor() {
        /**
         * 默认 BeanProcessor 只做大小写不敏感匹配，无法把 password_hash 映射到 passwordHash。
         * 这里把列名与属性名都去掉下划线/连字符并转小写后再比较，实现 snake_case 到 camelCase 的映射。
         */
        @Override
        protected int[] mapColumnsToProperties(ResultSetMetaData rsmd, PropertyDescriptor[] props) throws SQLException {
            int cols = rsmd.getColumnCount();
            int[] columnToProperty = new int[cols + 1];
            Arrays.fill(columnToProperty, NOT_FOUND);
            for (int col = 1; col <= cols; col++) {
                String columnName = rsmd.getColumnLabel(col);
                if (columnName == null || columnName.isEmpty()) {
                    columnName = rsmd.getColumnName(col);
                }
                String normalizedColumn = normalize(columnName);
                for (int i = 0; i < props.length; i++) {
                    if (normalize(props[i].getName()).equals(normalizedColumn)) {
                        columnToProperty[col] = i;
                        break;
                    }
                }
            }
            return columnToProperty;
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        protected Object processColumn(ResultSet rs, int index, Class<?> propType) throws SQLException {
            if (propType == String.class) {
                return rs.getString(index);
            }
            if (propType == LocalDateTime.class) {
                Timestamp ts = rs.getTimestamp(index);
                return ts == null ? null : ts.toLocalDateTime();
            }
            if (propType.isEnum()) {
                String s = rs.getString(index);
                return s == null ? null : Enum.valueOf((Class<? extends Enum>) propType.asSubclass(Enum.class), s);
            }
            return super.processColumn(rs, index, propType);
        }

        private String normalize(String name) {
            StringBuilder sb = new StringBuilder(name.length());
            for (int i = 0; i < name.length(); i++) {
                char ch = name.charAt(i);
                if (ch != '_' && ch != '-') {
                    sb.append(Character.toLowerCase(ch));
                }
            }
            return sb.toString();
        }
    };

    private static final BasicRowProcessor ROW = new BasicRowProcessor(PROCESSOR);

    private RowMappers() {
    }

    public static <T> ResultSetHandler<T> one(Class<T> type) {
        return new BeanHandler<T>(type, ROW);
    }

    public static <T> ResultSetHandler<List<T>> list(Class<T> type) {
        return new BeanListHandler<T>(type, ROW);
    }
}
