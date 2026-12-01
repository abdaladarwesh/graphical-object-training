package edu.ntg.backend.backend.framwork.database;

import edu.ntg.backend.backend.dto.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Service
public class ListOperation {

    @Autowired
    ConnectionManager connectionManager;


    private List<NTGField> getFields(Class cls) throws NoSuchMethodException {
        Field[] declaredFields = cls.getDeclaredFields();
        List<NTGField> fields = new ArrayList<>();
        for (Field field : declaredFields) {
            NTGColumn ntgColumn = field.getDeclaredAnnotation(NTGColumn.class);
            if (ntgColumn == null) {
                continue;
            }
            NTGField ntgField = new NTGField();
            ntgField.setName(field.getName());
            ntgField.setType(field.getType() == long.class ? 1 : 2);
            if (ntgColumn.name().isEmpty()) {
                ntgField.setDbName(field.getName());
            } else {
                ntgField.setDbName(ntgColumn.name().toLowerCase());
            }
            Class[] par = new Class[]{
                    ntgField.getType() == 1 ? long.class : String.class,
            };
            ntgField.setSetter(
                    cls.getDeclaredMethod("set" + getMethodNameWithFirstLetterCapital(field.getName()), par)
            );
            ntgField.setGetter(
                    cls.getDeclaredMethod("get" + getMethodNameWithFirstLetterCapital(field.getName()))
            );
            fields.add(ntgField);
        }
        return fields;
    }

    public <T> T save(T obj, Class cls) throws NoSuchMethodException, IllegalAccessException, SQLException, InvocationTargetException, InstantiationException {
        NTGTable tableAnnotation = getTableAnnotation(cls);

        List<NTGField> fields = getFields(cls);

        String query = buildInsertQuery(fields, tableAnnotation.name(), obj);

        NTGConnection connection = connectionManager.getConnection();
        try {
            connection.getConnection().setAutoCommit(true);
            Statement statement = connection.getStatement();
            statement.execute(query);

        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        } finally {
            connectionManager.freeResources(connection);
        }

        return obj;

    }

    public <T> T update(T obj, Class cls) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        NTGTable tableAnnotation = getTableAnnotation(cls);

        List<NTGField> fields = getFields(cls);

        String updateQuery = buildUpdateQuery(fields, obj, tableAnnotation.name());

        NTGConnection connection = connectionManager.getConnection();
        try {
            connection.getStatement().execute(updateQuery);

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            connectionManager.freeResources(connection);
        }

        return obj;


    }

    private NTGTable getTableAnnotation(Class cls) {
        NTGTable tableAnnotation = (NTGTable) cls.getDeclaredAnnotation(NTGTable.class);
        if (tableAnnotation == null) {
            throw new RuntimeException("Class " + cls.getName() + " doesn't have the annotation");
        }
        return tableAnnotation;
    }

    public List<?> getList(Class cls) throws SQLException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException {
        NTGTable tableAnnotation = getTableAnnotation(cls);

        // get the declared fields
        Field[] declaredFields = cls.getDeclaredFields();
        List<NTGField> fields = getFields(cls);
        String query = buildSelectAllQuery(fields, tableAnnotation.name());

        NTGConnection connection = connectionManager.getConnection();
        try {
            ResultSet res = connection.getStatement().executeQuery(query);
            List<Object> result = new ArrayList<>();
            while (res.next()) {
                Object obj = cls.getDeclaredConstructor().newInstance();

                for (NTGField field : fields) {
                    field.getSetter().invoke(obj, new Object[]{
                            field.getType() == 1 ? res.getLong(field.getDbName()) : res.getString(field.getDbName())
                    });
                }
                result.add(obj);
            }
            return result;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw ex;
        } finally {
            connectionManager.freeResources(connection);
        }
    }

    private String getMethodNameWithFirstLetterCapital(String fieldName) {
        return fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
    }

    private String buildSelectAllQuery(List<NTGField> fields, String tableName) {
        StringBuffer stringBuffer = new StringBuffer("Select ").append(fields.get(0).getDbName());

        for (int i = 1; i < fields.size(); i++) {
            stringBuffer.append(",");
            stringBuffer.append(fields.get(i).getDbName());
        }
        stringBuffer.append(" from ").append(tableName);
        return stringBuffer.toString();
    }

    private String buildInsertQuery(List<NTGField> fields, String tableName, Object obj) throws IllegalAccessException {
        StringBuffer stringBuffer = new StringBuffer("INSERT INTO ").append(tableName).append(" ( ");
        if (fields.get(0).getType() != 1) {
            stringBuffer.append("'").append(fields.get(0).getDbName()).append("'");
        } else {
            stringBuffer.append(fields.get(0).getDbName());
        }

        for (int i = 1; i < fields.size(); i++) {
            stringBuffer.append(",");
            stringBuffer.append(fields.get(i).getDbName());
        }

        stringBuffer.append(" ) ").append(" VALUES (");

        List<Object> values = getObjectFieldsValue(obj);

        stringBuffer.append(values.get(0));

        for (int i = 1; i < values.size(); i++) {
            stringBuffer.append(" , ");
            if (fields.get(i).getType() != 1) {
                stringBuffer.append("'").append(values.get(i)).append("'");
            } else {
                stringBuffer.append(values.get(i));
            }

        }

        stringBuffer.append(" );");

        return stringBuffer.toString();
    }

    private String buildUpdateQuery(List<NTGField> fields, Object obj, String tableName) throws InvocationTargetException, IllegalAccessException {
        StringBuffer query = new StringBuffer().append("UPDATE ").append(tableName).append(" SET ");
        query.append(fields.get(0).getDbName()).append("=").append(fields.get(0).getGetter().invoke(obj));
        for (int i = 1; i < fields.size(); i++) {
            NTGField field = fields.get(i);
            query.append(",");
            query.append(field.getDbName()).append("=");
            if (field.getType() != 1) {
                query.append("'").append(fields.get(i).getGetter().invoke(obj)).append("'");
            } else {
                query.append(fields.get(i).getGetter().invoke(obj));
            }
        }

        query.append(" WHERE id = ").append(fields.get(0).getGetter().invoke(obj));
        return query.toString();
    }

    private List<Object> getObjectFieldsValue(Object obj) throws IllegalAccessException {
        List<Object> values = new ArrayList<>();

        Field[] declaredFields = obj.getClass().getDeclaredFields();

        for (Field field : declaredFields) {
            field.setAccessible(true);
            values.add(field.get(obj));
        }
        return values;
    }


    public static void main(String[] args) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException, InstantiationException {
        ListOperation listOperation = new ListOperation();
        User user = new User();
        user.setEmail("abdaladarwesh");
        user.setFullName("hsakdha");
        user.setId(10);
        user.setPassword("lkjdasljd");
        user.setUserName("lkjjd");
        listOperation.update(user, User.class);
    }

}
