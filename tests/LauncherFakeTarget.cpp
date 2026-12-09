#include <filesystem>
#include <iostream>
#include <string>
int main(int argc,char** argv) {
    const bool mim=std::filesystem::path(argv[0]).filename().string().find("ffmpeg_MIM")!=std::string::npos;
    std::cout<<(mim?"MIM":"STOCK")<<"\n";
    for(int i=1;i<argc;++i)std::cout<<argv[i]<<"\n";
    return mim?23:29;
}
