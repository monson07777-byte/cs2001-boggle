New-Item -ItemType Directory -Force -Path out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Path src,test -Recurse -Filter *.java).FullName
java -cp out tests.TestRunner
