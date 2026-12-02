FROM tomcat:9.0.119-jdk8
# Copy your custom WAR file into the Tomcat webapps directory
COPY target/lonestar.war /usr/local/tomcat/webapps/
