module org.network {
    requires org.apache.logging.log4j;
    requires org.model;
    requires org.services;
    requires com.fasterxml.jackson.databind;
    requires jdk.sctp;

    exports org.network.rpcprotocol;
    exports org.network.utils;
    exports org.network.jsonrpotocol;
}