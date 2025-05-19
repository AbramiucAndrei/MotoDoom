module org.server {
    requires org.network;
    requires org.persistence;
    requires org.services;
    requires org.model;

    requires org.apache.logging.log4j;

    exports org.server;
}