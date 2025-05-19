module org.persistence {
    requires org.apache.logging.log4j;
    requires org.model;

    requires java.sql;
    requires org.hibernate.orm.core;
    requires java.naming;

    exports org.persistence;
    exports org.persistence.repository.jdbc;
    exports org.persistence.repository.hiber;
}