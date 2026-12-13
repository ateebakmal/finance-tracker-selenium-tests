# Test-runner image for the Finance Tracker Selenium suite.
#
# markhobson/maven-chrome already contains Chrome, ChromeDriver, Maven and a
# JDK, which is exactly the combination the test stage needs. Building on top of
# it lets us bake the Maven dependencies into the image, so the Jenkins test
# stage does not re-download Selenium on every push.
#
#   docker build -t finance-tracker-tests:latest .
#   docker run --rm --network finance-tracker_default \
#       -e APP_URL=http://frontend finance-tracker-tests:latest
FROM markhobson/maven-chrome:jdk-17

WORKDIR /tests

# ChromeDriver ships on the PATH in this image; BaseTest reads this variable so
# Selenium Manager never tries to download a second copy at runtime.
ENV CHROMEDRIVER=/usr/local/bin/chromedriver

# Resolve dependencies first, in their own layer. Editing a test file then
# rebuilds in seconds instead of re-fetching the whole dependency tree.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src

# -B  batch mode: no ANSI progress spinners in the Jenkins console log.
CMD ["mvn", "-B", "test"]
