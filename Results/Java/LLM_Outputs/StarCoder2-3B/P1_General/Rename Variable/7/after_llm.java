```
t.getDialect() );
         }
         else {
            return new StandardBasicType( StandardBasicTypes.LONG_TYPE );
         }
      }
   }
}
package org.hibernate.type;

import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.type.descriptor.java.JavaTypeDescriptor;
import org.hibernate.type.descriptor.sql.BasicBinder;
import org.hibernate.type.descriptor.sql.BasicExtractor;
import org.hibernate.type.descriptor.sql.SqlTypeDescriptor;

/**
 * A {@link BasicType} that maps to the SQL {@code LONG} type.
 *
 * @author 
 */
public class LongType extends AbstractSingleColumnStandardBasicType<Long> {
   private static final long serialVersionUID = -7333856673466666777L;

   public LongType() {
      super( Long.class, StandardBasicTypes.LONG );
   }

   @Override
   public SqlTypeDescriptor<Long> getSqlTypeDescriptor() {
      return new LongTypeDescriptor();
   }

   @Override
   public BasicBinder<Long> getBasicBinder(SharedSessionContractImplementor session) {
      return new BasicBinder<Long>() {
         @Override
         public void doBind(Long value, PreparedStatement statement, int index, SharedSessionContractImplementor session) throws SQLException {
            statement.setLong( index, value );
         }
      };
   }

   @Override
   public BasicExtractor<Long> getBasicExtractor(SharedSessionContractImplementor session) {
      return new BasicExtractor<Long>() {
         @Override
         public Long doExtract(ResultSet rs, int colIndex, SharedSessionContractImplementor session) throws SQLException {
            return rs.getLong( colIndex );
         }
      };
   }

   private static class LongTypeDescriptor extends JavaTypeDescriptor<Long> implements SqlTypeDescriptor<Long> {
      private static final long serialVersionUID = -7333856673466666777L;

      @Override
      public int getSqlType() {
         return Types.LONG;
      }

      @Override
      public boolean isMutable() {
         return true;
      }

      @Override
      public boolean isEqual(Long x, Long y) throws HibernateException {
         return x == null? y == null : x.equals( y );
      }

      @Override
      public boolean isDirty(Long x, Long y, boolean before) throws HibernateException {
         return!isEqual( x, y );
      }

      @Override
      public boolean isDirty(Long x, Long y, boolean before, Object owner, SessionFactoryImplementor factory) throws HibernateException {
         return!isEqual( x, y );
      }

      @Override
      public boolean isDirty(Long x, Long y, boolean before, Object owner, SessionFactoryImplementor factory, Object context) throws HibernateException {
         return!isEqual( x, y );
      }

      @Override
      public boolean isEqual(Object x, Object y) throws HibernateException {
         return isEqual( (Long) x, (Long) y );
      }

      @Override
      public boolean isDirty(Object x, Object y, boolean before) throws HibernateException {
         return isDirty( (Long) x, (Long) y, before );
      }

      @Override
      public boolean isDirty(Object x, Object y, boolean before, Object owner, SessionFactoryImplementor factory) throws HibernateException {
         return isDirty( (Long) x, (Long) y, before, owner, factory );
      }

      @Override
      public boolean isDirty(Object x, Object y, boolean before, Object owner, SessionFactoryImplementor factory, Object context) throws HibernateException {
         return isDirty( (Long) x, (Long) y, before, owner, factory );
      }

      @Override
      public boolean isEqual(Object x, Object y, Object context) throws HibernateException {
         return isEqual( (Long) x, (Long) y );
      }

      @Override
      public boolean isDirty(Object x, Object y, boolean before, Object owner, SessionFactoryImplementor factory, Object context) throws HibernateException {
         return isDirty( (Long) x, (Long) y, before, owner, factory );
      }

      @Override
      public boolean isEqual(Object x, Object y, Object owner, SessionFactoryImplementor factory) throws HibernateException {
         return isEqual( (Long) x, (Long) y );
      }

      @Override
      public boolean isDirty(Object x, Object y, boolean before, Object owner, SessionFactoryImplementor factory) throws HibernateException {
         return isDirty( (Long) x, (Long) y, before, owner, factory );
      }

      @Override
      public boolean isEqual(Object x, Object y, Object owner, SessionFactoryImplementor factory, Object context) throws HibernateException {
         return isEqual( (Long) x, (Long) y );
      }

      @Override
      public boolean isDirty(Object x, Object y, boolean before, Object owner, SessionFactoryImplementor factory, Object context) throws HibernateException {
         return isDirty( (Long) x, (Long) y, before, owner, factory );
      }

      @Override
      public Long deepCopy(Long value) {
         return value;
      }

      @Override
      public Serializable disassemble(Long value) {
         return value;
      }

      @Override
      public Long assemble(Serializable cached, Object owner) {
         return (Long) cached;
      }

      @Override
      public Object replace(Object original, Object target, Object owner, SessionFactoryImplementor factory) {
         return original;
      }

      @Override
      public Object nullSafeGet(ResultSet rs, String[] names, Object owner, SharedSessionContractImplementor session, Object context) throws HibernateException, SQLException {
         return rs.getLong( names[0] );
      }

      @Override
      public void nullSafeSet(PreparedStatement st, Object value, int index, SharedSessionContractImplementor session) throws HibernateException, SQLException {
         st.setLong( index, (Long) value );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18, Object optionalObject19) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18, Object optionalObject19, Object optionalObject20) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18, Object optionalObject19, Object optionalObject20, Object optionalObject21) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18, Object optionalObject19, Object optionalObject20, Object optionalObject21, Object optionalObject22) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18, Object optionalObject19, Object optionalObject20, Object optionalObject21, Object optionalObject22, Object optionalObject23) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18, Object optionalObject19, Object optionalObject20, Object optionalObject21, Object optionalObject22, Object optionalObject23, Object optionalObject24) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18, Object optionalObject19, Object optionalObject20, Object optionalObject21, Object optionalObject22, Object optionalObject23, Object optionalObject24, Object optionalObject25) throws HibernateException, SQLException {
         return rs.getLong( name );
      }

      @Override
      public Object get(ResultSet rs, String name, SharedSessionContractImplementor session, Object owner, Object context, Object optionalObject, Object optionalObject2, Object optionalObject3, Object optionalObject4, Object optionalObject5, Object optionalObject6, Object optionalObject7, Object optionalObject8, Object optionalObject9, Object optionalObject10, Object optionalObject11, Object optionalObject12, Object optionalObject13, Object optionalObject14, Object optionalObject15, Object optionalObject16, Object optionalObject17, Object optionalObject18, Object optionalObject19, Object optionalObject20, Object optionalObject21, Object optionalObject22, Object optionalObject23, Object optionalObject24, Object optionalObject25