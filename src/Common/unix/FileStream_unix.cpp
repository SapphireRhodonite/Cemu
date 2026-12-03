#include "Common/unix/FileStream_unix.h"
#include <cstdarg>

fs::path findPathCI(const fs::path& path)
{
	if (fs::exists(path)) return path;

	fs::path fName = path.filename();
	fs::path parentPath = path.parent_path();
	if (parentPath.empty())
		parentPath = ".";
	else if (!fs::exists(parentPath))
		parentPath = findPathCI(parentPath);

	std::error_code listErr;
	for (auto&& dirEntry : fs::directory_iterator(parentPath, listErr))
		if (boost::iequals(dirEntry.path().filename().string(), fName.string()))
			return dirEntry;

	return parentPath / fName;
}

FileStreamUnix* FileStreamUnix::openFile(std::string_view path)
{
	return openFile2(path, false);
}

FileStreamUnix* FileStreamUnix::openFile(const wchar_t* path, bool allowWrite)
{
	return openFile2(path, allowWrite);
}

FileStreamUnix* FileStreamUnix::openFile2(const fs::path& path, bool allowWrite)
{
	FileStreamUnix* fs = new FileStreamUnix(path, true, allowWrite);
	if (fs->m_isValid)
		return fs;
	delete fs;
	return nullptr;
}

FileStreamUnix* FileStreamUnix::createFile(const wchar_t* path)
{
	return createFile2(path);
}

FileStreamUnix* FileStreamUnix::createFile(std::string_view path)
{
	return createFile2(path);
}

FileStreamUnix* FileStreamUnix::createFile2(const fs::path& path)
{
	FileStreamUnix* fs = new FileStreamUnix(path, false, false);
	if (fs->m_isValid)
		return fs;
	delete fs;
	return nullptr;
}

std::optional<std::vector<uint8>> FileStreamUnix::LoadIntoMemory(const fs::path& path)
{
	FileStreamUnix* fs = openFile2(path);
	if (!fs)
		return std::nullopt;
	uint64 fileSize = fs->GetSize();
	if (fileSize > 0xFFFFFFFFull)
	{
		delete fs;
		return std::nullopt;
	}
	std::optional<std::vector<uint8>> v(fileSize);
	if (fs->readData(v->data(), (uint32)fileSize) != (uint32)fileSize)
	{
		delete fs;
		return std::nullopt;
	}
	delete fs;
	return v;
}

void FileStreamUnix::SetPosition(uint64 pos)
{
	cemu_assert(m_isValid);
	if (m_prevOperationWasWrite)
		m_fileStream.seekp((std::streampos)pos);
	else
		m_fileStream.seekg((std::streampos)pos);
}

uint64 FileStreamUnix::GetSize()
{
	cemu_assert(m_isValid);
	auto currentPos = m_fileStream.tellg();
	m_fileStream.seekg(0, std::ios::end);
	auto fileSize = m_fileStream.tellg();
	m_fileStream.seekg(currentPos, std::ios::beg);
	uint64 fs = (uint64)fileSize;
	return fs;
}

bool FileStreamUnix::SetEndOfFile()
{
	cemu_assert(m_isValid);
	const auto pos = m_prevOperationWasWrite ? m_fileStream.tellp() : m_fileStream.tellg();
	if (pos < 0)
		return false;
	m_fileStream.flush();
	std::error_code ec;
	fs::resize_file(m_path, (uintmax_t)pos, ec);
	m_fileStream.clear();
	SetPosition((uint64)pos);
	return !ec;
}

void FileStreamUnix::extract(std::vector<uint8>& data)
{
	uint64 fileSize = GetSize();
	SetPosition(0);
	data.resize(fileSize);
	readData(data.data(), fileSize);
}

void FileStreamUnix::Flush()
{
    m_fileStream.flush();
}

uint32 FileStreamUnix::readData(void* data, uint32 length)
{
	SyncReadWriteSeek(false);
	m_fileStream.read((char*)data, length);
	size_t bytesRead = m_fileStream.gcount();
	return (uint32)bytesRead;
}

bool FileStreamUnix::readU64(uint64& v)
{
	return readData(&v, sizeof(uint64)) == sizeof(uint64);
}

bool FileStreamUnix::readU32(uint32& v)
{
	return readData(&v, sizeof(uint32)) == sizeof(uint32);
}

bool FileStreamUnix::readU8(uint8& v)
{
	return readData(&v, sizeof(uint8)) == sizeof(uint8);
}

bool FileStreamUnix::readLine(std::string& line)
{
	line.clear();
	uint8 c;
	bool isEOF = true;
	while (readU8(c))
	{
		isEOF = false;
		if (c == '\r')
			continue;
		if (c == '\n')
			break;
		line.push_back((char)c);
	}
	return !isEOF;
}

sint32 FileStreamUnix::writeData(const void* data, sint32 length)
{
	SyncReadWriteSeek(true);
	m_fileStream.write((const char*)data, length);
	return length;
}

void FileStreamUnix::writeU64(uint64 v)
{
	writeData(&v, sizeof(uint64));
}

void FileStreamUnix::writeU32(uint32 v)
{
	writeData(&v, sizeof(uint32));
}

void FileStreamUnix::writeU8(uint8 v)
{
	writeData(&v, sizeof(uint8));
}

void FileStreamUnix::writeStringFmt(const char* format, ...)
{
	char buffer[2048];
	va_list args;
	va_start(args, format);
	vsnprintf(buffer, sizeof(buffer), format, args);
	writeData(buffer, (sint32)strlen(buffer));
}

void FileStreamUnix::writeString(const char* str)
{
	writeData(str, (sint32)strlen(str));
}

void FileStreamUnix::writeLine(const char* str)
{
	writeData(str, (sint32)strlen(str));
	writeData("\r\n", 2);
}

FileStreamUnix::~FileStreamUnix()
{
	if (m_isValid)
	{
		m_fileStream.close();
	}
	//	CloseHandle(m_hFile);
}

FileStreamUnix::FileStreamUnix(const fs::path& path, bool isOpen, bool isWriteable)
{
	fs::path CIPath = findPathCI(path);
	m_path = CIPath;
	if (isOpen)
	{
		m_fileStream.open(CIPath, isWriteable ? (std::ios_base::in | std::ios_base::out | std::ios_base::binary) : (std::ios_base::in | std::ios_base::binary));
		m_isValid = m_fileStream.is_open();
	}
	else
	{
		m_fileStream.open(CIPath, std::ios_base::in | std::ios_base::out | std::ios_base::binary | std::ios_base::trunc);
		m_isValid = m_fileStream.is_open();
	}
	if(m_isValid && fs::is_directory(path))
	{
		m_isValid = false;
		m_fileStream.close();
	}
}

void FileStreamUnix::SyncReadWriteSeek(bool nextOpIsWrite)
{
	// nextOpIsWrite == false -> read. Otherwise write
	if (nextOpIsWrite == m_prevOperationWasWrite)
		return;
	if (nextOpIsWrite)
		m_fileStream.seekp(m_fileStream.tellg(), std::ios::beg);
	else
		m_fileStream.seekg(m_fileStream.tellp(), std::ios::beg);

	m_prevOperationWasWrite = nextOpIsWrite;
}

bool FileStreamUnix::WriteFileAtomic(const fs::path& path, std::span<uint8> fileData, bool allowTargetFileRename)
{
	std::error_code ec;
	fs::path altPath = path;
	altPath.replace_extension( _utf8ToPath(_pathToUtf8(altPath.extension()).append("_tmp")));
	FileStreamUnix* fsAlt = FileStreamUnix::createFile2(altPath);
	if (!fsAlt)
		return false;
	if (fsAlt->writeData(fileData.data(), fileData.size()) != fileData.size())
	{
		delete fsAlt;
		fs::remove(altPath, ec);
		return false;
	}
	fsAlt->Flush();
	delete fsAlt;
	fs::rename(altPath, path, ec);
	if (ec)
	{
		// the target file might be in use, try to rename it if allowed
		// this isn't strictly atomic
		if (allowTargetFileRename)
		{
			fs::path backupPath = path;
			backupPath.replace_extension( _utf8ToPath(_pathToUtf8(backupPath.extension()).append(".backup")));
			std::error_code ec;
			fs::rename(path, backupPath, ec);
			if (ec)
			{
				cemuLog_log(LogType::Force, "Failed to atomically replace file {}, error {}", _pathToUtf8(path), ec.message());
				fs::remove(altPath, ec);
				return false;
			}
			// target file renamed, try to replace it again
			fs::rename(altPath, path, ec);
			if (ec)
			{
				cemuLog_log(LogType::Force, "Failed to atomically replace file {}, error {}", _pathToUtf8(path), ec.message());
				fs::rename(backupPath, path, ec); // try to undo rename
				if (ec)
					cemuLog_log(LogType::Force, "Failed to restore original file {}, error {}", _pathToUtf8(path), ec.message());
				fs::remove(altPath, ec);
				return false;
			}
		}
		else if (ec)
		{
			cemuLog_log(LogType::Force, "Failed to atomically replace file {}, error {}", _pathToUtf8(path), ec.message());
			fs::remove(altPath, ec);
			return false;
		}
	}
	return true;
}