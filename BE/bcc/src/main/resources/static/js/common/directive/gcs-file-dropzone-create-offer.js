(function () {
    'use strict';
    var app = angular.module('BijinApp');

    app.directive('gcsFileDropzone', function () {
        return {
            restrict: 'A',
            scope: {
                newFiles: '=ngModel',
                required: '=',
                images: '=',
                noImgFlg: '=noImageFlg'
            },
            require: 'ngModel',
            link: function (scope, element, attrs, ngModelController) {
                var checkSize, checkLength, isTypeValid, processDragOverOrEnter, validMimeTypes, readerOnLoad, attachTopMark, drawImagePreview, cancel, openModal, newImageDictionary, existingImageDictionary, imageId, init, processSelectFile;

                newImageDictionary = {};
                existingImageDictionary = {};
                imageId = 0;

                function validate(value) {
                    //requiredが指定されている場合　バリデーションを設定
                    if (attrs.required) {
                        var valid = (scope.newFiles && scope.newFiles.length > 0) ? true : false;
                        ngModelController.$setValidity('fileDropzone', valid);
                    }
                    return value;
                }

                cancel = function (event) {
                    var target = event.srcElement || event.target;
                    var currentTarget = event.currentTarget || event.this;
                    if (target.className == "entypo-cancel icon-xl") {
                        // New image
                        var image = newImageDictionary[currentTarget.id];
                        if (image) {
                            return scope.$apply(function () {
                                for (var i = 0; i < scope.newFiles.length; i++) {
                                    if (scope.newFiles[i] == image) {
                                        scope.newFiles.splice(i, 1);

                                        var currentTargetParent = currentTarget.parentNode;
                                        // if(event.currentTarget){
                                        //     currentTarget.remove();
                                        // }else{
                                        currentTargetParent.removeChild(currentTarget);
                                        scope.noImgFlg = true;
                                        // }
                                        return;
                                    }
                                }
                            });
                        } else {
                            return scope.$apply(function () {
                                // existing file
                                var image = existingImageDictionary[currentTarget.id];
                                if(Array.isArray(scope.newFiles)){
                                    scope.newFiles[currentTarget.id] = '';
                                }else{
                                    scope.newFiles = '';
                                }
                                var currentTargetParent = currentTarget.parentNode;
                                currentTargetParent.removeChild(currentTarget);
                                //drawNoImagePreview('/images/client/user.png');
                                scope.noImgFlg = true;
                            });
                        }
                    }
                };

                drawImagePreview = function (image, newImage, existingImage) {
                    // 画像サムネイルと削除ボタンの表示
                    var iconClass = "entypo-cancel";
                    var imageThumb;
                    // angular.element(imageThumb).append("<div class='dropzoneImageThumbDeleteButton'>" +
                    //     "<div class='" + iconClass + " icon-xl' style='cursor: pointer;top: -9px;left: -9px;bottom: 0;right: 0;color: black;position: relative;'></div>" +
                    //     "</div>").bind('click', cancel);
                    element.append(imageThumb);

                    if (newImage !== null) {
                        newImage.link = image;
                    }
                    newImageDictionary[imageId] = newImage;
                    existingImageDictionary[imageId] = existingImage;
                    imageId = imageId + 1;
                };

                processSelectFile = function(event) {
                    // ドロップエリアをクリックした場合の処理
                    event.stopPropagation();
                    event.preventDefault();
                    var selectedFiles = event.target.files;
                    for (var i = 0; i < selectedFiles.length; i++) {
                        var reader = new FileReader();
                        reader.onload = readerOnLoad;
                        reader.file = selectedFiles[i];
                        reader.readAsDataURL(selectedFiles[i]);
                        scope.noImgFlg = false;
                    }
                    event.target.value = null;
                    return false;
                }

                init = function () {
                    if (scope.newFiles) {
                        if(Array.isArray(scope.newFiles)){
                            for (var i = 0; i < scope.newFiles.length; i++) {
                                var image = scope.newFiles[i];
                                drawImagePreview('/' + image, null, image);
                            }
                            scope.noImgFlg = false;
                        }else{
                            var image = scope.newFiles;
                            var subdir = attrs.initSubdir;
                            drawImagePreview('/' + subdir + image, null, image);
                            scope.noImgFlg = false;
                        }
                    }else{
                        scope.noImgFlg = true;
                    }
                    //ファイル選択画面を開くためにinput要素を追加　画面上には表示されない
                    var fileInput = angular.element('<input type="file" class="img-input" id="' + attrs.name + '" ng-model="' + attrs.ngModel + '" />');
                    element.append(fileInput).bind('change', processSelectFile);
                };

                ngModelController.$parsers.unshift(validate);
                ngModelController.$formatters.unshift(validate);

                init();

                processDragOverOrEnter = function (event) {
                    //ファイルをドロップした場合の処理
                    if (event != null) {
                        event.preventDefault();
                    }
                    event.dataTransfer.dropEffect = 'copy';
                    return true;
                };

                validMimeTypes = attrs.gcsFileDropzone;
                checkSize = function (size) {
                    var _ref;
                    if (((_ref = attrs.maxFileSize) === (void 0) || _ref === '') || (size / 1024) / 1024 < attrs.maxFileSize) {
                        return true;
                    } else {
                        alert("アップロードできるファイルサイズは最大" + attrs.maxFileSize + " MB以下です");
                        return false;
                    }
                };
                checkLength = function (length) {
                    if (length < attrs.maxFileLength || length === '' || !attrs.maxFileLength) {
                        return true;
                    } else {
                        alert("ファイル登録可能数は" + attrs.maxFileLength + " 枚です");
                        return false;
                    }
                };

                openModal = function (event) {
                    var target = event.srcElement || event.target;
                    var currentTarget = event.currentTarget || event.this;
                    var image = newImageDictionary[currentTarget.id];
                    console.log('1a', image)
                    var link = URL.createObjectURL(image);
                    if (image) {
                        var inputModal = angular.element(`
                        <div id="image-detail" style="position: fixed; top: 0; left: 0; right: 0; bottom: 0; z-index: 1001">
                            <div class="close-modal" style="width: 100%; height: 100%; background: #000; opacity: 0.3"></div>
                            <div style="position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%);">
                                <div style="width: 390px; height: 420px; background: #fff; padding-top: 20px; border-radius: 3px;">
                                    <form class="block" name="forms.form" novalidate="">
                                        <div style="background: url('/images/client/icon_close_blue_black.png') no-repeat 95% 95%; height: 18px; cursor: pointer;" class="close-modal">
                                        </div>
                                        <div class="modal-container"; style="padding: 20px">  
                                            <div style="text-align: center; margin-bottom: 24px"><img style="width: 200px; height: 150px" src='${link}' /></div>
                                            <div style="color: #333; font-size: 14px; font-family: HiraginoSans-W6; margin-bottom: 6px">
                                                この画像の説明文
                                            </div>
                                            <textarea class="form-control"
                                                name=""
                                                placeholder="画像の下に表示されます。50文字まで入力できます。"
                                                id="Introduction"
                                                cols="10"
                                                rows="5"
                                            ></textarea>
                                        </div>
                                        <div style="padding: 20px; background: #f6f6f9">
                                            <div style="padding: 13px 20px; text-align: center; border-radius: 3px; background-color: #51b8b9; border-top: 1px solid #e5e5e5;">
                                                <a href="javascript:void(0)" style="color: #fff; font-family: HiraginoSans-W6; font-size: 16px;">保存</a>
                                            </div>
                                        <div>
                                    </form>
                                </div>
                            </div>
                        </div>
                        `);
                        element.append(inputModal)
                        $('.close-modal').on('click', function () {
                            $('#image-detail').remove();
                        })
                    }
                }

                isTypeValid = function (type) {
                    if ((validMimeTypes === (void 0) || validMimeTypes === '') || validMimeTypes.indexOf(type) > -1) {
                        return true;
                    } else {
                        alert("無効なファイルの種類  ファイルには、次のいずれかのタイプでなければなりません " + validMimeTypes);
                        return false;
                    }
                };



                readerOnLoad = function (event) {
                    //ファイル読み込み後、拡張子、サイズ、枚数のチェック。その後ファイル追加
                    var file, type, size, length;
                    file = event.target.file;
                    type = file.type;
                    size = file.size;
                    length = scope.newFiles ? scope.newFiles.length : '';
                    if (checkSize(size) && checkLength(length) && isTypeValid(type)) {
                        return scope.$apply(function () {
                            if (!scope.newFiles) {
                                scope.newFiles = new Array();
                            }
                            scope.newFiles.push(file);
                            drawImagePreview(event.target.result, file);
                        });
                    }
                };



                element.bind('dragover', processDragOverOrEnter);
                element.bind('dragenter', processDragOverOrEnter);
                return element.bind('drop', function (event) {
                    if (event != null) {
                        event.stopPropagation();
                        event.preventDefault();
                    }

                    var selectedFiles = event.dataTransfer.files;
                    for (var i = 0; i < selectedFiles.length; i++) {
                        var reader = new FileReader();
                        reader.onload = readerOnLoad;
                        reader.file = selectedFiles[i];
                        reader.readAsDataURL(selectedFiles[i]);
                    }
                    return false;
                });


            }
        };
    });
})();
