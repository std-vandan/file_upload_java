<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>File Upload & Download</title>
</head>
<body>

<h2>Upload File</h2>

<form action="upload" method="post" enctype="multipart/form-data">
    <input type="file" name="file" required>
    <br><br>
    <input type="submit" value="upload">
</form>

<br><br>

<a href="download">View & Download Files</a>

</body>
</html>
