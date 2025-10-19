(function () {
    'use strict';
    var app = angular.module('BijinApp');

    app.directive('gcsFileDropzone', function () {
        return {
            restrict: 'A',
            scope: {
                newFiles: '=ngModel',
                required: '=',
                images: '='
            },
            require: 'ngModel',
            link: function (scope, element, attrs, ngModelController) {
                var checkSize, isTypeValid, processDragOverOrEnter, processTap, validMimeTypes, readerOnLoad, drawImagePreview, cancel, newImageDictionary, existingImageDictionary, imageId, init;

                newImageDictionary = {};
                existingImageDictionary = {};
                imageId = 0;

                function validate(value) {
                    if (attrs.required) {
                        var valid = (scope.newFiles && scope.newFiles.length > 0) ? true : false;
                        ngModelController.$setValidity('fileDropzone', valid);
                    }
                    return value;
                }

                cancel = function (event) {
                    //TODO: find cleaner way to do this, Why does the click event on the button not work
                    if (event.srcElement.className == "entypo-cancel icon-xl") {
                        // New image
                        var image = newImageDictionary[event.currentTarget.id];
                        if (image) {
                            return scope.$apply(function () {
                                for (var i = 0; i < scope.newFiles.length; i++) {
                                    if (scope.newFiles[i] == image) {
                                        scope.newFiles.splice(i, 1);
                                        event.currentTarget.remove();
                                        return;
                                    }
                                }
                            });
                        } else {
                            // existing file
                            var image = existingImageDictionary[event.currentTarget.id];
                            image.delete = true;
                            event.currentTarget.remove();
                        }
                    }
                };

                drawImagePreview = function (image, newImage, existingImage) {
                    var iconClass = "entypo-cancel";
                    var imageThumb = angular.element("<div id='" + imageId + "' class='dropzoneImageThumb' style='background: url(" + image + ") no-repeat 0 0;background-size: cover;'></div>");
                    angular.element(imageThumb).append("<div class='dropzoneImageThumbDeleteButton'>" +
                        "<div class='" + iconClass + " icon-xl' style='cursor: pointer;top: -3px;left: -6px;bottom: 0;right: 0;color: black;position: relative;'></div>" +
                        "</div>").bind('click', cancel);

                    element.append(imageThumb);

                    newImageDictionary[imageId] = newImage;
                    existingImageDictionary[imageId] = existingImage;
                    imageId = imageId + 1;
                };

                init = function () {
                    if (scope.images) {
                        for (var i = 0; i < scope.images.length; i++) {
                            var image = scope.images[i];
                            drawImagePreview('/' + image.subDir + image.fileName, null, image);
                        }
                    }
                };

                ngModelController.$parsers.unshift(validate);
                ngModelController.$formatters.unshift(validate);

                init();

                processDragOverOrEnter = function (event) {
                    if (event != null) {
                        event.preventDefault();
                    }
                    event.dataTransfer.effectAllowed = 'copy';
                    return false;
                };

                validMimeTypes = attrs.gcsFileDropzone;
                checkSize = function (size) {
                    var _ref;
                    if (((_ref = attrs.maxFileSize) === (void 0) || _ref === '') || (size / 1024) / 1024 < attrs.maxFileSize) {
                        return true;
                    } else {
                        alert("ファイルがより小さく" + attrs.maxFileSize + " MBである必要があります");
                        return false;
                    }
                };

                isTypeValid = function (type) {
                    if ((validMimeTypes === (void 0) || validMimeTypes === '') || validMimeTypes.indexOf(type) > -1) {
                        return true;
                    } else {
                        alert("無効なファイルの種類  ファイルには、次のいずれかのタイプでなければなりません " + validMimeTypes);
                        return false;
                    }
                };



                readerOnLoad = function (event) {
                    var file, type, size;
                    file = event.target.file;
                    type = file.type;
                    size = file.size;
                    if (checkSize(size) && isTypeValid(type)) {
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
