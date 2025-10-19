(function(){
    'use strict';

    var app = angular.module('BijinApp');

    /**
     * レポートのキャスト一覧
     */
    app.controller('DraftImageController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'errorHandler', 'enterpriseSnsDraftResource', 'templateResource', '$localStorage',
            function ($scope, $modal, $window, bootstrapModal, errorHandler, enterpriseSnsDraftResource, templateResource, $localStorage) {

                let ctrl = this;
                $scope.$storage = $localStorage;
                const messageDetail = localStorage.getItem('messageDetail');
                const message = JSON.parse(messageDetail)
                ctrl.jobType = message.jobType;
                ctrl.jobId = message.jobId;
                ctrl.jobName = message.jobName;
                window.imgArray = [];
                ctrl.isUpdate = [];
                ctrl.isStart = true;

                ctrl.load = function () {

                    templateResource.getList( function (data) {
                        ctrl.templates = data;

                    }, function (err) {
                        errorHandler.handle(err);
                    });

                    ctrl.draftDetail = {}
                    
                    // 原稿詳細
                    enterpriseSnsDraftResource.getDetailDraft({snsPostDraftId: ctrl.snsPostDraftId, jobId: ctrl.jobId, modelId: ctrl.modelId}, async function(data){
                        ctrl.draftDetail = data.data;
                        if (ctrl.draftDetail.status != 0 || ctrl.draftDetail.imageList.length == 0) {
                            var elementButton = document.getElementById('btn-saveImage')
                            if (elementButton) {
                                elementButton.classList.add('disabled')
                            }
                        }
                        else {
                            var elementButton = document.getElementById('btn-saveImage')
                            if (elementButton) {
                                elementButton.classList.remove('disabled')
                            }

                            var elementBtn = document.getElementById('btn-upLoad');
                            if (elementBtn && ctrl.draftDetail.imageList.length > 9) {
                                elementBtn.style.display = 'none';
                            }
                        }
                    }, function(err){
                        errorHandler.handle(err);
                    });

                    enterpriseSnsDraftResource.getListDraft({jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
                        ctrl.draftList = data.data;
                    }, function(err){
                        errorHandler.handle(err);
                    });
                    
                }

                ctrl.getImageBlob = async function () {
                    const imgs = document.getElementsByClassName("img-bg");
                    let arr = new Array();
                    for (let i = 0; i < imgs.length; i++) {
                        let fileName = 'my-image' + i + '.png';
                        const canvas = document.createElement('canvas');
                        canvas.width = imgs.item(i).naturalWidth;
                        canvas.height = imgs.item(i).naturalHeight;

                        // Draw the image onto the canvas
                        const ctx = canvas.getContext('2d');
                        ctx.drawImage(imgs.item(i), 0, 0);

                        // Convert the canvas to a Blob
                        const blob = await new Promise(resolve => canvas.toBlob(resolve));
                        // Convert the Blob to a File object
                        const file = new File([blob], fileName, { type: 'image/png' });

                        // Do something with the File object
                        arr.push(file);
                    }
                    return arr;
                }

                /**
                 * 初期化
                 * @param page
                */
                ctrl.init = function(jobId, modelId, snsPostDraftId) {
                    ctrl.jobId = jobId;
                    ctrl.modelId = modelId;
                    ctrl.snsPostDraftId = snsPostDraftId;
                    ctrl.load();
                    ctrl.ImgUpload();
                }

                ctrl.getImage = async function (url) {
                    return await fetch(url).then((r) => r.blob())
                }

                ctrl.saveDraftImage = function () {
                    enterpriseSnsDraftResource.saveDraftImage({snsPostDraftId: ctrl.snsPostDraftId, imageArray: window.imgArray, isUpdate: ctrl.isUpdate}, function(data){
                        $window.history.back();
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                $(document).ready(() => {
                    lightbox.option({
                        'resizeDuration': 200,
                        'wrapAround': true,
                        'alwaysShowNavOnTouchDevices': true
                    })
                    var element = document.getElementById("delete-image");
                    if (element) {
                        element.addEventListener("click", function() {
                            var _element = document.getElementsByClassName('lb-image')
                            if (_element) {
                                var src = _element[0].src;
                                var _imageName = src.split('/')
                                var imageName = _imageName[_imageName.length - 1]
                            }
                            var instance = $modal.open({
                                templateUrl: 'image_confirm_delete_modal',
                                controller: 'ImageConfirmDeleteModalController as ctrl',
                                size: 'sm',
                                backdrop: 'static',
                                resolve: {
                                    draftDetail : function () {
                                        return  angular.copy(ctrl.draftDetail)
                                    },
                                    imageName : function () {
                                        return  angular.copy(imageName)
                                    },
                                    isUpdate : function () {
                                        return  ctrl.isUpdate
                                    },
                                    isStart :function () {
                                        return  ctrl.isStart
                                    },
                                }
                            });
                            instance.result.then(function(){
                                ctrl.isStart = false;
                                window.imgArray = window.imgArray;
                                if (window.imgArray && window.imgArray.length == 0) {
                                    var element = document.getElementById('btn-saveImage')
                                    if (element) {
                                        element.classList.add('disabled')
                                    }
                                }
                                if (window.imgArray.length < 10) {
                                    var element = document.getElementById('btn-upLoad')
                                    if (element) {
                                        element.style.display = 'unset'
                                    }
                                }
                            });
                        });
                    }
                })

                ctrl.adjustMessageText = function(text) {
                    //テキスト整形
                    if (text != null) {
                        if (text.length > 100) {
                            return text.substr(0, 100) + "...";
                        } else {
                            return text;
                        }
                    } else {
                        return "＊添付ファイル";
                    }
                }

                ctrl.checkShowDot = function () {
                    if (ctrl.draftList && ctrl.draftList.length !== 0) {
                        const check = ctrl.draftList.some((item) => {
                            return (item.status == 2 || item.status == 3 || item.status == 4) && !item.isView
                        })
                        return check;
                    }
                    return false
                }

                ctrl.changePage = function (path) {
                    $window.location = path;
                };

                ctrl.ImgUpload = function () {
                    var imgWrap = "";
                    if (window.imgArray.length == 0) {
                        var element = document.getElementById('btn-saveImage')
                        if (element) {
                            element.classList.add('disabled')
                        }
                    }
                  
                    $('.upload__inputfile').each(function () {
                        $(this).on('change', async function (e) {
                            if(ctrl.isStart){
                                ctrl.isStart = false;
                                const imageList = await ctrl.getImageBlob();
                                for(let i = 0; i < imageList.length ; i++){
                                        window.imgArray.push({ file: imageList.at(i), url: `/uploaded/snsdraft/${ctrl.draftDetail.snsPostDraftId}/images/${ctrl.draftDetail.imageList[i]}`, alt: '' })
                                        ctrl.isUpdate.push(ctrl.draftDetail.imageList[i].split('.')[1])
                                }
                            }

                            imgWrap = $(this).closest('.upload__box').find('.upload__img-wrap');
                            var maxLength = $(this).attr('data-max_length');

                            var files = e.target.files;
                            var filesArr = Array.prototype.slice.call(files);
                            filesArr.forEach(function (f, index) {

                                if (!['image/png', 'image/jpg', 'image/jpeg'].includes(f.type)) {
                                    alert('選択したファイルは画像ファイルではありません、またはサイズは5MB以上です。')
                                    return;
                                }

                                if (f.size > 5 * 1024 * 1024) {
                                    alert('選択したファイルは画像ファイルではありません、またはサイズは5MB以上です。')
                                    return;
                                }

                                if (window.imgArray.length >= 0) {
                                    var element = document.getElementById('btn-saveImage')
                                    if (element) {
                                        element.classList.remove('disabled')
                                    }
                                }

                                if (window.imgArray.length > 9) {
                                    alert('ファイル登録可能数は10枚です。')
                                    return false
                                } else {
                                    var len = 0;
                                    for (var i = 0; i < window.imgArray.length; i++) {
                                        if (window.imgArray[i] !== undefined) {
                                            len++;
                                        }
                                    }
                                    if (len > maxLength) {
                                        return false;
                                    } else {
                                        var link = URL.createObjectURL(f)
                                        window.imgArray.push({file: f, url: link});
                                        ctrl.isUpdate.push(f.type.split('/')[1])
                                        var html = "<div class='upload__img-box'><a href=" + link + " data-lightbox='gallery'><img src=" + link + " class='img-bg'></a></div>";
                                        imgWrap.append(html);
                                    }
                                }
                                if (window.imgArray.length > 9) {
                                    var element = document.getElementById('btn-upLoad')
                                    if (element) {
                                        element.style.display = 'none'
                                    }
                                }

                            });
                            e.target.value = ''
                        });
                    });
                  
                    $('body').on('click', ".upload__img-close", function (e) {
                        var file = $(this).parent().data("file");
                        for (var i = 0; i < window.imgArray.length; i++) {
                            if (window.imgArray[i].name === file) {
                            window.imgArray.splice(i, 1);
                            break;
                            }
                        }
                        $(this).parent().parent().remove();
                    });
                }

                ctrl.checkDisabled = function () {
                    if (ctrl.draftDetail.status != 0 || window.imgArray.length == 0) return true
                    return false
                } 

                $scope.goBack = function() {
                    $window.history.back();
                };

            }
        ]);
})();
