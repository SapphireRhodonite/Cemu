#if defined(__GNUC__) && defined(__aarch64__)
#define ATTRIBUTE_ARM_AES __attribute__((target("aes")))
#define ATTRIBUTE_ARM_CRC __attribute__((target("crc")))
#define ATTRIBUTE_AVX2
#define ATTRIBUTE_SSE41
#define ATTRIBUTE_AESNI
#elif defined(__GNUC__)
#define ATTRIBUTE_AVX2 __attribute__((target("avx2")))
#define ATTRIBUTE_SSE41 __attribute__((target("sse4.1")))
#define ATTRIBUTE_AESNI __attribute__((target("aes")))
#else
#define ATTRIBUTE_AVX2
#define ATTRIBUTE_SSE41
#define ATTRIBUTE_AESNI
#endif

#include <string>

class CPUFeaturesImpl
{
public:
	CPUFeaturesImpl();

	std::string GetCPUName(); // empty if not available
	std::string GetCommaSeparatedExtensionList();

	struct
	{
		bool ssse3{ false };
		bool sse4_1{ false };
		bool avx{ false };
		bool avx2{ false };
		bool lzcnt{ false };
		bool movbe{ false };
		bool bmi2{ false };
		bool fastPext{ false }; // use PEXT instead of shifts and masks
		bool aesni{ false };
		bool invariant_tsc{ false };
	}x86;
	struct
	{
		bool aes{ false };
		bool pmull{ false };
		bool crc32{ false };
		bool atomics{ false };
		bool fp16{ false };
		bool dotprod{ false };
	}arm64;
private:
	std::string m_cpuBrandName;
};

extern CPUFeaturesImpl g_CPUFeatures;
